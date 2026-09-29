<?php

namespace App\Http\Controllers\Manager;

use App\Http\Controllers\Controller;
use App\Models\Exam;
use App\Models\Subject;
use App\Models\User;
use App\Models\Notification;
use App\Services\ActivityLogger;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;

class ManagerController extends Controller
{
    public function dashboard()
    {
        $stats = [
            'new_submitted' => Exam::where('status', Exam::STATUS_SUBMITTED)->count(),
            'reviewing' => Exam::where('status', Exam::STATUS_REVIEWING)->count(),
            'need_revision' => Exam::where('status', Exam::STATUS_NEED_REVISION)->count(),
            'approved' => Exam::where('status', Exam::STATUS_APPROVED)->count(),
        ];

        $pendingExams = Exam::whereIn('status', [Exam::STATUS_SUBMITTED, Exam::STATUS_REVIEWING])
            ->with(['creator', 'subject', 'questions'])
            ->latest()
            ->take(8)
            ->get();

        $recentApproved = Exam::where('status', Exam::STATUS_APPROVED)
            ->with(['creator', 'subject', 'questions'])
            ->latest('updated_at')
            ->take(5)
            ->get();

        return view('manager.dashboard', compact('stats', 'pendingExams', 'recentApproved'));
    }

    public function index(Request $request)
    {
        $query = Exam::with(['creator', 'subject', 'questions'])->latest();

        if ($request->filled('status')) {
            $query->where('status', $request->status);
        } else {
            // Mặc định ưu tiên các đề cần xử lý
            $query->orderByRaw("CASE WHEN status = 'SUBMITTED' THEN 1 WHEN status = 'REVIEWING' THEN 2 WHEN status = 'NEED_REVISION' THEN 3 ELSE 4 END");
        }

        if ($request->filled('subject_id')) {
            $query->where('subject_id', $request->subject_id);
        }

        if ($request->filled('teacher_id')) {
            $query->where('created_by', $request->teacher_id);
        }

        if ($request->filled('search')) {
            $query->where(function($q) use ($request) {
                $q->where('title', 'like', '%' . $request->search . '%')
                  ->orWhere('code', 'like', '%' . $request->search . '%');
            });
        }

        $exams = $query->paginate(15)->withQueryString();
        $subjects = Subject::all();
        $teachers = User::where('role', User::ROLE_TEACHER)->get();

        return view('manager.exams.index', compact('exams', 'subjects', 'teachers'));
    }

    public function show(Exam $exam)
    {
        // Nếu đề đang là SUBMITTED thì tự động chuyển sang REVIEWING (đang kiểm tra)
        if ($exam->status === Exam::STATUS_SUBMITTED) {
            $exam->update(['status' => Exam::STATUS_REVIEWING]);
            ActivityLogger::log('review_exam', $exam, "Phòng Quản lý bắt đầu kiểm tra đề thi {$exam->title}");
        }

        $exam->load(['creator', 'subject', 'questions.options']);

        // Phân tích ma trận đề (số câu dễ, trung bình, khó)
        $difficultyMatrix = [
            'easy' => $exam->questions->where('difficulty', 'easy')->count(),
            'medium' => $exam->questions->where('difficulty', 'medium')->count(),
            'hard' => $exam->questions->where('difficulty', 'hard')->count(),
        ];

        return view('manager.exams.show', compact('exam', 'difficultyMatrix'));
    }

    // Yêu cầu Giảng viên chỉnh sửa đề thi
    public function requestRevision(Request $request, Exam $exam)
    {
        $request->validate([
            'review_feedback' => 'required|string|min:5',
        ]);

        $exam->update([
            'status' => Exam::STATUS_NEED_REVISION,
            'review_feedback' => $request->review_feedback,
        ]);

        // Gửi thông báo đến Giảng viên đã tạo đề
        Notification::create([
            'user_id' => $exam->created_by,
            'title' => 'Đề thi cần chỉnh sửa',
            'content' => "Phòng Quản lý yêu cầu chỉnh sửa đề thi [{$exam->title}]: {$request->review_feedback}",
            'type' => 'warning',
            'link' => route('exams.revise', $exam->id),
        ]);

        ActivityLogger::log('request_revision_exam', $exam, "Yêu cầu chỉnh sửa đề thi {$exam->title}: {$request->review_feedback}");

        return redirect()->route('manager.exams.index')->with('success', 'Đã chuyển trạng thái yêu cầu chỉnh sửa và thông báo đến Giảng viên!');
    }

    // Duyệt đề thi
    public function approve(Exam $exam)
    {
        if ($exam->questions()->count() === 0) {
            return back()->with('error', 'Đề thi không có câu hỏi nào, không thể duyệt!');
        }

        $exam->update([
            'status' => Exam::STATUS_APPROVED,
            'review_feedback' => null,
        ]);

        // Gửi thông báo đến Giảng viên
        Notification::create([
            'user_id' => $exam->created_by,
            'title' => 'Đề thi đã được duyệt',
            'content' => "Chúc mừng! Đề thi [{$exam->title}] đã được Phòng Quản lý phê duyệt chính thức.",
            'type' => 'success',
            'link' => route('exams.show', $exam->id),
        ]);

        // Gửi thông báo đến Phòng Khảo thí
        $examOfficers = User::where('role', User::ROLE_EXAMINATION)->get();
        foreach ($examOfficers as $officer) {
            Notification::create([
                'user_id' => $officer->id,
                'title' => 'Có đề thi mới được duyệt',
                'content' => "Đề thi [{$exam->title}] môn {$exam->subject->name} đã được duyệt và sẵn sàng để tổ chức thi.",
                'type' => 'info',
                'link' => route('examination.sessions.create'),
            ]);
        }

        ActivityLogger::log('approve_exam', $exam, "Duyệt đề thi chính thức: {$exam->title}");

        return redirect()->route('manager.exams.index')->with('success', 'Đã duyệt đề thi thành công! Đề thi đã đủ điều kiện để Phòng Khảo thí sử dụng.');
    }

    // Trộn đề / Trộn đáp án để tạo mã đề mới
    public function shuffle(Request $request, Exam $exam)
    {
        if ($exam->status !== Exam::STATUS_APPROVED) {
            return back()->with('error', 'Chỉ có thể trộn đề đối với đề thi đã được duyệt!');
        }

        $request->validate([
            'variant_code' => 'required|string|max:20|unique:exams,code',
        ]);

        DB::beginTransaction();
        try {
            // Tạo bản sao đề thi với mã đề mới
            $newExam = Exam::create([
                'title' => $exam->title . ' (Mã ' . $request->variant_code . ')',
                'code' => $request->variant_code,
                'subject_id' => $exam->subject_id,
                'duration_minutes' => $exam->duration_minutes,
                'total_points' => $exam->total_points,
                'status' => Exam::STATUS_APPROVED,
                'created_by' => $exam->created_by,
                'version' => 1,
            ]);

            // Lấy danh sách câu hỏi và xáo trộn thứ tự
            $questions = $exam->questions()->pluck('questions.id')->shuffle();
            $syncData = [];
            foreach ($questions as $idx => $qId) {
                $syncData[$qId] = ['order_index' => $idx + 1];
            }
            $newExam->questions()->sync($syncData);

            ActivityLogger::log('shuffle_exam', $newExam, "Tạo mã đề hoán vị {$newExam->code} từ đề gốc {$exam->code}");
            DB::commit();

            return redirect()->route('manager.approved_exams')->with('success', "Đã tạo thành công mã đề hoán vị mới: {$newExam->code}!");
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->with('error', 'Lỗi khi tạo mã đề hoán vị: ' . $e->getMessage());
        }
    }

    // Kho đề thi đã duyệt
    public function approvedExams(Request $request)
    {
        $query = Exam::where('status', Exam::STATUS_APPROVED)
            ->with(['creator', 'subject', 'questions'])
            ->latest('updated_at');

        if ($request->filled('subject_id')) {
            $query->where('subject_id', $request->subject_id);
        }

        if ($request->filled('teacher_id')) {
            $query->where('created_by', $request->teacher_id);
        }

        if ($request->filled('search')) {
            $query->where('title', 'like', '%' . $request->search . '%');
        }

        $exams = $query->paginate(15)->withQueryString();
        $subjects = Subject::all();
        $teachers = User::where('role', User::ROLE_TEACHER)->get();

        return view('manager.approved_exams', compact('exams', 'subjects', 'teachers'));
    }
}
