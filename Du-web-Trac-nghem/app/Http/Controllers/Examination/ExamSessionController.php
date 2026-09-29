<?php

namespace App\Http\Controllers\Examination;

use App\Http\Controllers\Controller;
use App\Models\ExamSession;
use App\Models\ExaminationPeriod;
use App\Models\Subject;
use App\Models\Exam;
use App\Models\ExamRoom;
use App\Models\ExamCandidate;
use App\Models\User;
use App\Services\ActivityLogger;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class ExamSessionController extends Controller
{
    public function index(Request $request)
    {
        $query = ExamSession::with(['period', 'subject', 'exam', 'rooms'])
            ->withCount('candidates')
            ->latest();

        if ($request->filled('period_id')) {
            $query->where('examination_period_id', $request->period_id);
        }

        if ($request->filled('subject_id')) {
            $query->where('subject_id', $request->subject_id);
        }

        if ($request->filled('status')) {
            $query->where('status', $request->status);
        }

        $sessions = $query->paginate(15)->withQueryString();
        $periods = ExaminationPeriod::latest()->get();
        $subjects = Subject::all();

        return view('examination.sessions.index', compact('sessions', 'periods', 'subjects'));
    }

    public function create()
    {
        $periods = ExaminationPeriod::where('status', '!=', 'closed')->latest()->get();
        $subjects = Subject::all();
        // CHỈ lấy đề thi đã được Phòng Quản lý duyệt!
        $approvedExams = Exam::where('status', Exam::STATUS_APPROVED)->with('subject')->get();
        $rooms = ExamRoom::where('status', 'available')->get();

        return view('examination.sessions.create', compact('periods', 'subjects', 'approvedExams', 'rooms'));
    }

    public function store(Request $request)
    {
        $request->validate([
            'examination_period_id' => 'required|exists:examination_periods,id',
            'subject_id' => 'required|exists:subjects,id',
            'exam_id' => [
                'required',
                'exists:exams,id',
                // Ràng buộc nghiêm ngặt: Đề thi BẮT BUỘC phải ở trạng thái APPROVED
                function ($attribute, $value, $fail) {
                    $exam = Exam::find($value);
                    if (!$exam || $exam->status !== Exam::STATUS_APPROVED) {
                        $fail('Chỉ được phép sử dụng đề thi đã được Phòng Quản lý phê duyệt (APPROVED)!');
                    }
                },
            ],
            'title' => 'required|string|max:255',
            'session_date' => 'required|date',
            'start_time' => 'required',
            'end_time' => 'required|after:start_time',
            'duration_minutes' => 'required|integer|min:5|max:300',
            'rooms' => 'required|array|min:1',
            'rooms.*' => 'exists:exam_rooms,id',
        ]);

        DB::beginTransaction();
        try {
            $session = ExamSession::create([
                'examination_period_id' => $request->examination_period_id,
                'subject_id' => $request->subject_id,
                'exam_id' => $request->exam_id,
                'title' => $request->title,
                'session_date' => $request->session_date,
                'start_time' => $request->start_time,
                'end_time' => $request->end_time,
                'duration_minutes' => $request->duration_minutes,
                'status' => ExamSession::STATUS_SCHEDULED,
                'created_by' => auth()->id(),
            ]);

            // Gắn các phòng thi được chọn vào ca thi
            foreach ($request->rooms as $roomId) {
                $room = ExamRoom::find($roomId);
                $session->rooms()->attach($roomId, ['capacity' => $room->capacity]);
            }

            ActivityLogger::log('create_exam_session', $session, "Tạo ca thi mới: {$session->title} ({$session->session_date})");
            DB::commit();

            return redirect()->route('examination.sessions.show', $session->id)->with('success', 'Đã tạo ca thi thành công! Tiếp theo hãy xếp danh sách thí sinh vào phòng.');
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->withInput()->with('error', 'Lỗi khi tạo ca thi: ' . $e->getMessage());
        }
    }

    public function show(ExamSession $session)
    {
        $session->load([
            'period',
            'subject',
            'exam.questions',
            'rooms',
            'candidates.student',
            'candidates.room',
            'invigilatorAssignments.user',
            'incidents.reporter',
            'violations.student'
        ]);

        $totalCapacity = $session->rooms->sum(fn($r) => $r->pivot->capacity);

        return view('examination.sessions.show', compact('session', 'totalCapacity'));
    }

    public function edit(ExamSession $session)
    {
        $periods = ExaminationPeriod::latest()->get();
        $subjects = Subject::all();
        $approvedExams = Exam::where('status', Exam::STATUS_APPROVED)->get();
        $rooms = ExamRoom::all();
        $selectedRooms = $session->rooms->pluck('id')->toArray();

        return view('examination.sessions.edit', compact('session', 'periods', 'subjects', 'approvedExams', 'rooms', 'selectedRooms'));
    }

    public function update(Request $request, ExamSession $session)
    {
        $request->validate([
            'examination_period_id' => 'required|exists:examination_periods,id',
            'subject_id' => 'required|exists:subjects,id',
            'exam_id' => 'required|exists:exams,id',
            'title' => 'required|string|max:255',
            'session_date' => 'required|date',
            'start_time' => 'required',
            'end_time' => 'required',
            'duration_minutes' => 'required|integer|min:5',
            'rooms' => 'required|array|min:1',
            'rooms.*' => 'exists:exam_rooms,id',
        ]);

        $exam = Exam::findOrFail($request->exam_id);
        if ($exam->status !== Exam::STATUS_APPROVED) {
            return back()->with('error', 'Đề thi gắn vào ca thi phải có trạng thái ĐÃ DUYỆT (APPROVED)!');
        }

        DB::beginTransaction();
        try {
            $session->update($request->only([
                'examination_period_id',
                'subject_id',
                'exam_id',
                'title',
                'session_date',
                'start_time',
                'end_time',
                'duration_minutes',
            ]));

            $session->rooms()->sync($request->rooms);

            ActivityLogger::log('update_exam_session', $session, "Cập nhật ca thi: {$session->title}");
            DB::commit();

            return redirect()->route('examination.sessions.show', $session->id)->with('success', 'Đã cập nhật ca thi thành công!');
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->with('error', 'Lỗi khi cập nhật ca thi: ' . $e->getMessage());
        }
    }

    // Giao diện và xử lý xếp sinh viên vào ca/phòng thi
    public function candidateForm(ExamSession $session)
    {
        $session->load('rooms', 'candidates.student');
        
        // Lấy danh sách tất cả sinh viên
        $assignedStudentIds = $session->candidates->pluck('student_id')->toArray();
        $availableStudents = User::where('role', User::ROLE_STUDENT)
            ->whereNotIn('id', $assignedStudentIds)
            ->get();

        return view('examination.sessions.candidates', compact('session', 'availableStudents'));
    }

    public function assignCandidates(Request $request, ExamSession $session)
    {
        $request->validate([
            'student_ids' => 'required|array|min:1',
            'student_ids.*' => 'exists:users,id',
            'exam_room_id' => 'required|exists:exam_rooms,id',
        ]);

        $room = ExamRoom::findOrFail($request->exam_room_id);
        
        // Kiểm tra xem phòng thi này có thuộc ca thi không
        if (!$session->rooms->contains($room->id)) {
            return back()->with('error', 'Phòng thi đã chọn không thuộc ca thi này!');
        }

        // Kiểm tra sức chứa của phòng thi
        $currentCandidatesInRoom = ExamCandidate::where('exam_session_id', $session->id)
            ->where('exam_room_id', $room->id)
            ->count();

        $studentsToAddCount = count($request->student_ids);

        if ($currentCandidatesInRoom + $studentsToAddCount > $room->capacity) {
            return back()->with('error', "Không thể xếp thêm {$studentsToAddCount} sinh viên! Phòng {$room->code} chỉ có sức chứa {$room->capacity} chỗ (hiện đã xếp {$currentCandidatesInRoom} thí sinh).");
        }

        DB::beginTransaction();
        try {
            $seatStart = $currentCandidatesInRoom + 1;
            foreach ($request->student_ids as $idx => $studentId) {
                ExamCandidate::create([
                    'exam_session_id' => $session->id,
                    'exam_room_id' => $room->id,
                    'student_id' => $studentId,
                    'seat_number' => $room->code . '-' . str_pad($seatStart + $idx, 2, '0', STR_PAD_LEFT),
                    'check_in_status' => ExamCandidate::CHECKIN_NOT,
                ]);
            }

            ActivityLogger::log('assign_exam_candidates', $session, "Xếp {$studentsToAddCount} thí sinh vào phòng {$room->code} của ca thi {$session->title}");
            DB::commit();

            return redirect()->route('examination.sessions.show', $session->id)->with('success', "Đã xếp {$studentsToAddCount} thí sinh vào phòng {$room->code} thành công!");
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->with('error', 'Lỗi khi xếp thí sinh: ' . $e->getMessage());
        }
    }

    public function removeCandidate(ExamSession $session, ExamCandidate $candidate)
    {
        $candidate->delete();
        ActivityLogger::log('remove_exam_candidate', $session, "Xóa thí sinh #{$candidate->student_id} khỏi ca thi");

        return back()->with('success', 'Đã hủy đăng ký thí sinh khỏi ca thi!');
    }

    // Cập nhật trạng thái tiến độ ca thi
    public function updateStatus(Request $request, ExamSession $session)
    {
        $request->validate([
            'status' => 'required|in:SCHEDULED,OPEN,IN_PROGRESS,FINISHED,CANCELLED',
        ]);

        $session->update(['status' => $request->status]);
        ActivityLogger::log('update_session_progress', $session, "Chuyển trạng thái ca thi sang {$request->status}");

        return back()->with('success', "Đã cập nhật trạng thái ca thi sang: {$request->status}!");
    }

    public function destroy(ExamSession $session)
    {
        if ($session->candidates()->count() > 0) {
            return back()->with('error', 'Ca thi đã có danh sách thí sinh, vui lòng xóa thí sinh trước khi xóa ca thi!');
        }

        $session->rooms()->detach();
        $session->delete();

        ActivityLogger::log('delete_exam_session', $session, "Xóa ca thi {$session->title}");

        return redirect()->route('examination.sessions.index')->with('success', 'Đã xóa ca thi thành công!');
    }
}
