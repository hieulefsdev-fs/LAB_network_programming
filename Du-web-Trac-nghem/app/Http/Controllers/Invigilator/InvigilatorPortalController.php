<?php

namespace App\Http\Controllers\Invigilator;

use App\Http\Controllers\Controller;
use App\Models\InvigilatorAssignment;
use App\Models\ExamSession;
use App\Models\ExamRoom;
use App\Models\ExamCandidate;
use App\Models\ExamAttempt;
use App\Models\ExamIncident;
use App\Models\ExamViolation;
use App\Models\User;
use App\Services\ActivityLogger;
use Carbon\Carbon;
use Illuminate\Http\Request;

class InvigilatorPortalController extends Controller
{
    public function dashboard()
    {
        $userId = auth()->id();
        $today = Carbon::today()->toDateString();

        $assignments = InvigilatorAssignment::where('user_id', $userId)
            ->with(['session.subject', 'room'])
            ->latest()
            ->get();

        $todayAssignments = $assignments->filter(function($a) use ($today) {
            return $a->session && $a->session->session_date->toDateString() === $today;
        });

        $myIncidentsCount = ExamIncident::where('reported_by', $userId)->count();
        $myViolationsCount = ExamViolation::where('reported_by', $userId)->count();

        return view('invigilator.dashboard', compact('assignments', 'todayAssignments', 'myIncidentsCount', 'myViolationsCount'));
    }

    public function sessions()
    {
        $userId = auth()->id();

        $assignments = InvigilatorAssignment::where('user_id', $userId)
            ->with(['session.subject', 'session.period', 'room'])
            ->paginate(10);

        return view('invigilator.sessions.index', compact('assignments'));
    }

    // Giám sát phòng thi trực tiếp & Điểm danh thí sinh
    public function monitor(ExamSession $session, ExamRoom $room)
    {
        // Kiểm tra xem cán bộ có được phân công phòng này không
        $isAssigned = InvigilatorAssignment::where('exam_session_id', $session->id)
            ->where('exam_room_id', $room->id)
            ->where('user_id', auth()->id())
            ->exists();

        if (!$isAssigned && !auth()->user()->isAdmin()) {
            abort(403, 'Bạn không được phân công coi thi tại phòng thi này.');
        }

        $session->load('subject');

        // Danh sách thí sinh trong phòng
        $candidates = ExamCandidate::where('exam_session_id', $session->id)
            ->where('exam_room_id', $room->id)
            ->with(['student'])
            ->get();

        // Lấy thông tin bài làm thi của thí sinh trong ca thi này
        $attempts = ExamAttempt::where('exam_session_id', $session->id)
            ->where('exam_room_id', $room->id)
            ->get()
            ->keyBy('student_id');

        $incidents = ExamIncident::where('exam_session_id', $session->id)
            ->where('exam_room_id', $room->id)
            ->with(['student', 'reporter'])
            ->latest()
            ->get();

        $violations = ExamViolation::where('exam_session_id', $session->id)
            ->where('exam_room_id', $room->id)
            ->with(['student', 'reporter'])
            ->latest()
            ->get();

        return view('invigilator.sessions.monitor', compact('session', 'room', 'candidates', 'attempts', 'incidents', 'violations'));
    }

    // Cập nhật trạng thái điểm danh thí sinh
    public function updateCheckIn(Request $request, ExamCandidate $candidate)
    {
        $request->validate([
            'check_in_status' => 'required|in:not_checked_in,checked_in,absent,disqualified',
            'notes' => 'nullable|string',
        ]);

        $candidate->update([
            'check_in_status' => $request->check_in_status,
            'check_in_at' => $request->check_in_status === 'checked_in' ? now() : null,
            'notes' => $request->notes ?: $candidate->notes,
        ]);

        ActivityLogger::log('checkin_candidate', $candidate, "Cập nhật điểm danh thí sinh {$candidate->student->name}: {$candidate->check_in_status}");

        return back()->with('success', "Đã cập nhật trạng thái điểm danh cho thí sinh {$candidate->student->name}!");
    }

    // Lập biên bản vi phạm quy chế thi
    public function storeViolation(Request $request, ExamSession $session, ExamRoom $room)
    {
        $request->validate([
            'student_id' => 'required|exists:users,id',
            'violation_type' => 'required|string|max:255',
            'description' => 'required|string',
            'penalty_applied' => 'required|in:warning,deduct_50,disqualify',
        ]);

        $violation = ExamViolation::create([
            'exam_session_id' => $session->id,
            'exam_room_id' => $room->id,
            'student_id' => $request->student_id,
            'violation_type' => $request->violation_type,
            'description' => $request->description,
            'penalty_applied' => $request->penalty_applied,
            'reported_by' => auth()->id(),
        ]);

        $student = User::find($request->student_id);
        ActivityLogger::log('create_exam_violation', $violation, "Lập biên bản vi phạm đối với sinh viên {$student->name}: {$violation->violation_type}");

        return back()->with('success', "Đã lập biên bản vi phạm quy chế cho sinh viên {$student->name} thành công!");
    }

    // Lập biên bản sự cố thi
    public function storeIncident(Request $request, ExamSession $session, ExamRoom $room)
    {
        $request->validate([
            'title' => 'required|string|max:255',
            'description' => 'required|string',
            'student_id' => 'nullable|exists:users,id',
            'status' => 'required|in:open,resolving,resolved',
        ]);

        $incident = ExamIncident::create([
            'exam_session_id' => $session->id,
            'exam_room_id' => $room->id,
            'student_id' => $request->student_id,
            'title' => $request->title,
            'description' => $request->description,
            'status' => $request->status,
            'reported_by' => auth()->id(),
        ]);

        ActivityLogger::log('create_exam_incident', $incident, "Lập biên bản sự cố tại phòng {$room->code}: {$incident->title}");

        return back()->with('success', "Đã ghi nhận biên bản sự cố thi thành công!");
    }
}
