<?php

namespace App\Http\Controllers\Faculty;

use App\Http\Controllers\Controller;
use App\Models\ExamSession;
use App\Models\ExamRoom;
use App\Models\InvigilatorAssignment;
use App\Models\User;
use App\Models\Notification;
use App\Services\ActivityLogger;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class FacultyPortalController extends Controller
{
    public function dashboard()
    {
        $facultyId = auth()->user()->faculty_id;

        // Lấy danh sách ca thi sắp diễn ra
        $sessionsQuery = ExamSession::with(['subject.major', 'rooms', 'invigilatorAssignments.user']);
        
        if ($facultyId) {
            $sessionsQuery->whereHas('subject.major', function($q) use ($facultyId) {
                $q->where('faculty_id', $facultyId);
            });
        }

        $sessions = $sessionsQuery->latest()->take(6)->get();

        $teachers = User::whereIn('role', [User::ROLE_TEACHER, User::ROLE_INVIGILATOR]);
        if ($facultyId) {
            $teachers->where('faculty_id', $facultyId);
        }
        $teachersCount = $teachers->count();

        $assignmentsCount = InvigilatorAssignment::whereHas('session', function($q) use ($facultyId) {
            if ($facultyId) {
                $q->whereHas('subject.major', fn($m) => $m->where('faculty_id', $facultyId));
            }
        })->count();

        return view('faculty.dashboard', compact('sessions', 'teachersCount', 'assignmentsCount'));
    }

    public function sessions(Request $request)
    {
        $facultyId = auth()->user()->faculty_id;

        $query = ExamSession::with(['subject.major', 'rooms', 'invigilatorAssignments.user'])->latest();

        if ($facultyId) {
            $query->whereHas('subject.major', function($q) use ($facultyId) {
                $q->where('faculty_id', $facultyId);
            });
        }

        if ($request->filled('session_date')) {
            $query->whereDate('session_date', $request->session_date);
        }

        $sessions = $query->paginate(10)->withQueryString();

        return view('faculty.sessions.index', compact('sessions'));
    }

    public function showSession(ExamSession $session)
    {
        $session->load(['subject', 'rooms', 'invigilatorAssignments.user', 'candidates']);
        $facultyId = auth()->user()->faculty_id;

        $teachers = User::whereIn('role', [User::ROLE_TEACHER, User::ROLE_INVIGILATOR]);
        if ($facultyId) {
            $teachers->where('faculty_id', $facultyId);
        }
        $availableTeachers = $teachers->get();

        return view('faculty.sessions.assign', compact('session', 'availableTeachers'));
    }

    public function assignInvigilator(Request $request, ExamSession $session)
    {
        $request->validate([
            'exam_room_id' => 'required|exists:exam_rooms,id',
            'user_id' => 'required|exists:users,id',
            'role_type' => 'required|in:invigilator,supervisor',
        ]);

        $userId = $request->user_id;
        $sessionDate = $session->session_date;
        $startTime = $session->start_time;
        $endTime = $session->end_time;

        // KIỂM TRA TRÁNH PHÂN CÔNG MỘT NGƯỜI VÀO HAI CA BỊ TRÙNG THỜI GIAN
        $conflict = InvigilatorAssignment::where('user_id', $userId)
            ->whereHas('session', function($q) use ($sessionDate, $startTime, $endTime, $session) {
                $q->where('id', '!=', $session->id)
                  ->whereDate('session_date', $sessionDate)
                  ->where(function($timeQ) use ($startTime, $endTime) {
                      $timeQ->where(function($overlap) use ($startTime, $endTime) {
                          $overlap->where('start_time', '<', $endTime)
                                  ->where('end_time', '>', $startTime);
                      });
                  });
            })
            ->with('session.rooms')
            ->first();

        if ($conflict) {
            $conflictingSession = $conflict->session;
            return back()->with('error', "Cảnh báo trùng lịch! Cán bộ/Giảng viên đã được phân công coi thi tại ca [{$conflictingSession->title}] ({$conflictingSession->start_time} - {$conflictingSession->end_time}) cùng ngày!");
        }

        // Tạo hoặc cập nhật phân công
        $assignment = InvigilatorAssignment::updateOrCreate(
            [
                'exam_session_id' => $session->id,
                'exam_room_id' => $request->exam_room_id,
                'user_id' => $userId,
            ],
            [
                'role_type' => $request->role_type,
                'assigned_by' => auth()->id(),
                'status' => 'assigned',
            ]
        );

        $assignedUser = User::find($userId);
        $room = ExamRoom::find($request->exam_room_id);

        // Gửi thông báo đến cán bộ được phân công
        Notification::create([
            'user_id' => $userId,
            'title' => 'Lịch phân công coi thi mới',
            'content' => "Khoa đã phân công bạn coi thi tại Ca [{$session->title}], Phòng [{$room->code}], lúc {$session->start_time} ngày {$session->session_date->format('d/m/Y')}.",
            'type' => 'info',
            'link' => route('invigilator.dashboard'),
        ]);

        ActivityLogger::log('assign_invigilator', $assignment, "Khoa phân công {$assignedUser->name} coi thi tại phòng {$room->code} - ca {$session->title}");

        return back()->with('success', "Đã phân công cán bộ {$assignedUser->name} coi thi thành công!");
    }

    public function removeAssignment(ExamSession $session, InvigilatorAssignment $assignment)
    {
        $userName = $assignment->user->name ?? 'cán bộ';
        $assignment->delete();

        ActivityLogger::log('remove_invigilator_assignment', $session, "Khoa hủy phân công coi thi của {$userName}");

        return back()->with('success', "Đã hủy phân công coi thi của {$userName}!");
    }

    // Xem lịch coi thi của từng giảng viên trong khoa
    public function teacherSchedules(Request $request)
    {
        $facultyId = auth()->user()->faculty_id;
        $teachersQuery = User::whereIn('role', [User::ROLE_TEACHER, User::ROLE_INVIGILATOR])
            ->with(['invigilatorAssignments.session.subject', 'invigilatorAssignments.room']);

        if ($facultyId) {
            $teachersQuery->where('faculty_id', $facultyId);
        }

        if ($request->filled('search')) {
            $teachersQuery->where('name', 'like', '%' . $request->search . '%');
        }

        $teachers = $teachersQuery->paginate(10)->withQueryString();

        return view('faculty.teachers.schedules', compact('teachers'));
    }
}
