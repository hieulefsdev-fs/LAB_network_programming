<?php

namespace App\Http\Controllers\Teacher;

use App\Http\Controllers\Controller;
use App\Models\Exam;
use App\Models\Subject;
use App\Models\Question;
use App\Models\Notification;
use App\Models\User;
use App\Services\ActivityLogger;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;

class ExamController extends Controller
{
    public function index(Request $request)
    {
        $query = Exam::where('created_by', auth()->id())
            ->with(['subject', 'questions'])
            ->latest();

        if ($request->filled('subject_id')) {
            $query->where('subject_id', $request->subject_id);
        }

        if ($request->filled('status')) {
            $query->where('status', $request->status);
        }

        $exams = $query->paginate(10)->withQueryString();
        $subjects = Subject::all();

        return view('teacher.exams.index', compact('exams', 'subjects'));
    }

    public function create()
    {
        $subjects = Subject::all();
        return view('teacher.exams.create', compact('subjects'));
    }

    public function store(Request $request)
    {
        $request->validate([
            'title' => 'required|string|max:255',
            'code' => 'nullable|string|max:50',
            'subject_id' => 'required|exists:subjects,id',
            'duration_minutes' => 'required|integer|min:5|max:300',
            'total_points' => 'required|numeric|min:1|max:100',
        ]);

        $code = $request->code ?: ('DE-' . strtoupper(Str::random(6)));

        $exam = Exam::create([
            'title' => $request->title,
            'code' => $code,
            'subject_id' => $request->subject_id,
            'duration_minutes' => $request->duration_minutes,
            'total_points' => $request->total_points,
            'status' => Exam::STATUS_DRAFT,
            'created_by' => auth()->id(),
        ]);

        ActivityLogger::log('create_exam', $exam, "Tạo đề thi mới: {$exam->title} ({$exam->code})");

        return redirect()->route('exams.build', $exam->id)->with('success', 'Tạo đề thi thành công! Vui lòng chọn các câu hỏi từ ngân hàng cho đề thi.');
    }

    public function show(Exam $exam)
    {
        $this->authorizeTeacher($exam);
        $exam->load(['subject', 'questions.options']);
        return view('teacher.exams.show', compact('exam'));
    }

    public function edit(Exam $exam)
    {
        $this->authorizeTeacher($exam);

        if ($exam->status === Exam::STATUS_APPROVED) {
            return back()->with('error', 'Đề thi đã được duyệt chính thức, không thể sửa thông tin chung!');
        }

        $subjects = Subject::all();
        return view('teacher.exams.edit', compact('exam', 'subjects'));
    }

    public function update(Request $request, Exam $exam)
    {
        $this->authorizeTeacher($exam);

        if ($exam->status === Exam::STATUS_APPROVED) {
            return back()->with('error', 'Đề thi đã được duyệt chính thức, không thể sửa!');
        }

        $request->validate([
            'title' => 'required|string|max:255',
            'code' => 'nullable|string|max:50',
            'subject_id' => 'required|exists:subjects,id',
            'duration_minutes' => 'required|integer|min:5|max:300',
            'total_points' => 'required|numeric|min:1|max:100',
        ]);

        $exam->update([
            'title' => $request->title,
            'code' => $request->code ?: $exam->code,
            'subject_id' => $request->subject_id,
            'duration_minutes' => $request->duration_minutes,
            'total_points' => $request->total_points,
        ]);

        ActivityLogger::log('update_exam', $exam, "Cập nhật đề thi {$exam->title}");

        return redirect()->route('exams.index')->with('success', 'Đã cập nhật thông tin đề thi thành công!');
    }

    // Chọn câu hỏi cho đề thi
    public function build(Exam $exam)
    {
        $this->authorizeTeacher($exam);

        if ($exam->status === Exam::STATUS_APPROVED) {
            return back()->with('error', 'Đề thi đã được duyệt, không thể thay đổi cấu trúc câu hỏi!');
        }

        $questions = Question::where('subject_id', $exam->subject_id)
            ->with('options')
            ->latest()
            ->get();

        $selectedQuestions = $exam->questions->pluck('id')->toArray();

        return view('teacher.exams.build', compact('exam', 'questions', 'selectedQuestions'));
    }

    // Lưu câu hỏi vào đề
    public function storeQuestions(Request $request, Exam $exam)
    {
        $this->authorizeTeacher($exam);

        if ($exam->status === Exam::STATUS_APPROVED) {
            return back()->with('error', 'Đề thi đã được duyệt, không thể thay đổi cấu trúc câu hỏi!');
        }

        $request->validate([
            'questions' => 'nullable|array',
            'questions.*' => 'exists:questions,id'
        ]);

        $selectedIds = $request->questions ?? [];
        $syncData = [];
        foreach ($selectedIds as $idx => $qId) {
            $syncData[$qId] = ['order_index' => $idx + 1];
        }

        $exam->questions()->sync($syncData);

        ActivityLogger::log('configure_exam_questions', $exam, "Cập nhật " . count($syncData) . " câu hỏi vào đề thi {$exam->title}");

        return redirect()->route('exams.show', $exam->id)->with('success', 'Đã lưu cấu hình danh sách câu hỏi cho đề thi!');
    }

    // Nộp đề thi cho Phòng Quản lý duyệt
    public function submitReview(Exam $exam)
    {
        $this->authorizeTeacher($exam);

        if ($exam->questions()->count() === 0) {
            return back()->with('error', 'Đề thi chưa có câu hỏi nào! Vui lòng chọn câu hỏi trước khi nộp.');
        }

        if ($exam->status === Exam::STATUS_APPROVED) {
            return back()->with('info', 'Đề thi này đã được duyệt từ trước.');
        }

        $exam->update([
            'status' => Exam::STATUS_SUBMITTED,
            'version' => $exam->version + 1,
        ]);

        // Gửi thông báo đến tài khoản Phòng Quản lý
        $managers = User::where('role', User::ROLE_MANAGER)->get();
        $subjectName = $exam->subject->name ?? '';
        foreach ($managers as $manager) {
            Notification::create([
                'user_id' => $manager->id,
                'title' => 'Đề thi mới cần duyệt',
                'content' => "Giảng viên " . auth()->user()->name . " vừa nộp đề thi [{$exam->title}] ({$subjectName}) để kiểm duyệt.",
                'type' => 'info',
                'link' => route('manager.exams.show', $exam->id),
            ]);
        }

        ActivityLogger::log('submit_exam_review', $exam, "Nộp đề thi {$exam->title} cho Phòng Quản lý");

        return back()->with('success', 'Đã nộp đề thi cho Phòng Quản lý kiểm tra và duyệt thành công!');
    }

    // Xem lịch sử phản hồi và sửa đề khi bị yêu cầu chỉnh sửa
    public function revise(Exam $exam)
    {
        $this->authorizeTeacher($exam);
        $exam->load(['subject', 'questions.options']);
        return view('teacher.exams.revise', compact('exam'));
    }

    public function destroy(Exam $exam)
    {
        $this->authorizeTeacher($exam);

        if ($exam->status === Exam::STATUS_APPROVED) {
            return back()->with('error', 'Không thể xóa đề thi đã được duyệt chính thức!');
        }

        if ($exam->sessions()->count() > 0) {
            return back()->with('error', 'Đề thi đã được xếp vào ca thi, không thể xóa!');
        }

        DB::beginTransaction();
        try {
            $exam->questions()->detach();
            $exam->delete();
            ActivityLogger::log('delete_exam', $exam, "Xóa đề thi: {$exam->title}");
            DB::commit();
            return redirect()->route('exams.index')->with('success', 'Đã xóa đề thi thành công!');
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->with('error', 'Lỗi khi xóa đề thi: ' . $e->getMessage());
        }
    }

    public function results(Exam $exam)
    {
        $this->authorizeTeacher($exam);
        $attempts = \App\Models\ExamAttempt::where('exam_id', $exam->id)
            ->where('status', 'submitted')
            ->with(['student', 'session'])
            ->orderBy('total_score', 'desc')
            ->get();

        return view('teacher.exams.results', compact('exam', 'attempts'));
    }

    public function exportCsv(Exam $exam)
    {
        $this->authorizeTeacher($exam);

        $attempts = \App\Models\ExamAttempt::where('exam_id', $exam->id)
            ->where('status', 'submitted')
            ->with('student')
            ->get();

        $filename = "bang_diem_" . Str::slug($exam->title) . ".csv";

        $headers = [
            "Content-type"        => "text/csv; charset=UTF-8",
            "Content-Disposition" => "attachment; filename=$filename",
            "Pragma"              => "no-cache",
            "Cache-Control"       => "must-revalidate, post-check=0, pre-check=0",
            "Expires"             => "0"
        ];

        $callback = function() use($attempts) {
            $file = fopen('php://output', 'w');
            fputs($file, "\xEF\xBB\xBF"); // UTF-8 BOM
            fputcsv($file, ['MSSV / Mã cán bộ', 'Họ và Tên', 'Điểm số', 'Lần cảnh báo (Tab)', 'Thời gian nộp bài']);

            foreach ($attempts as $attempt) {
                fputcsv($file, [
                    $attempt->student->code ?? $attempt->student_id,
                    $attempt->student->name ?? 'N/A',
                    $attempt->total_score,
                    $attempt->cheat_count ?? 0,
                    $attempt->completed_at ? \Carbon\Carbon::parse($attempt->completed_at)->format('H:i d/m/Y') : 'N/A'
                ]);
            }
            fclose($file);
        };

        return response()->stream($callback, 200, $headers);
    }

    private function authorizeTeacher(Exam $exam)
    {
        if ($exam->created_by != auth()->id() && !auth()->user()->isAdmin()) {
            abort(403, 'Bạn không có quyền thao tác trên đề thi này.');
        }
    }
}
