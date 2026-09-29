<?php

namespace App\Http\Controllers;

use App\Models\Exam;
use App\Models\ExamAttempt;
use App\Models\ExamCandidate;
use App\Models\ExamSession;
use App\Models\Notification;
use App\Models\Question;
use App\Models\QuestionOption;
use App\Models\RegradeRequest;
use App\Models\StudentAnswer;
use App\Models\Subject;
use App\Services\ActivityLogger;
use Carbon\Carbon;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class StudentController extends Controller
{
    public function dashboard()
    {
        $studentId = auth()->id();

        // 1. Lịch thi được phân công (Chỉ hiển thị các ca thi mà sinh viên được phân vào)
        $myCandidates = ExamCandidate::where('student_id', $studentId)
            ->with(['session.subject', 'session.period', 'session.exam', 'room'])
            ->get();

        // 2. Lịch sử bài làm thi
        $attempts = ExamAttempt::where('student_id', $studentId)
            ->with(['exam.subject', 'session'])
            ->latest()
            ->get();

        // 3. Đơn phúc khảo
        $regrades = RegradeRequest::where('student_id', $studentId)
            ->with(['subject', 'examAttempt'])
            ->latest()
            ->get();

        // 4. Thông báo mới nhất
        $notifications = Notification::where('user_id', $studentId)
            ->latest()
            ->take(5)
            ->get();

        // 5. Môn học có thể thi thử
        $practiceSubjects = Subject::has('major')->get();

        return view('student.dashboard', compact('myCandidates', 'attempts', 'regrades', 'notifications', 'practiceSubjects'));
    }

    // Vào thi từ Ca thi được xếp lịch
    public function startExam(Request $request, ExamSession $session)
    {
        $studentId = auth()->id();

        // 1. Kiểm tra thí sinh có trong danh sách thi không
        $candidate = ExamCandidate::where('exam_session_id', $session->id)
            ->where('student_id', $studentId)
            ->first();

        if (!$candidate) {
            return back()->with('error', 'Bạn không có tên trong danh sách thí sinh của ca thi này!');
        }

        // 2. Kiểm tra trạng thái điểm danh
        if ($candidate->check_in_status === ExamCandidate::CHECKIN_DISQUALIFIED) {
            return back()->with('error', 'Bạn không đủ điều kiện dự thi ca này theo quyết định của Hội đồng thi!');
        }

        // 3. Kiểm tra trạng thái ca thi (phải là OPEN hoặc IN_PROGRESS)
        if (!in_array($session->status, [ExamSession::STATUS_OPEN, ExamSession::STATUS_IN_PROGRESS])) {
            return back()->with('error', 'Ca thi hiện tại chưa mở hoặc đã kết thúc!');
        }

        // 4. Kiểm tra khung giờ thi (Ngày thi và Giờ thi)
        $today = Carbon::today()->toDateString();
        $sessionDate = $session->session_date->toDateString();
        
        if ($today !== $sessionDate) {
            return back()->with('error', "Chưa tới ngày thi! Ngày thi chính thức là: " . $session->session_date->format('d/m/Y'));
        }

        $nowTime = Carbon::now()->format('H:i:s');
        if ($nowTime < $session->start_time) {
            return back()->with('error', "Chưa tới giờ thi! Giờ bắt đầu ca thi là: " . $session->start_time);
        }

        if ($nowTime > $session->end_time && $session->status !== ExamSession::STATUS_IN_PROGRESS) {
            return back()->with('error', "Đã quá giờ thi quy định của ca thi này!");
        }

        // 5. Kiểm tra đề thi đã được gắn và đã duyệt chưa
        $exam = $session->exam;
        if (!$exam || $exam->status !== Exam::STATUS_APPROVED) {
            return back()->with('error', 'Đề thi của ca này chưa được phê duyệt chính thức!');
        }

        // 6. Kiểm tra xem sinh viên đã có attempt chưa
        $existingAttempt = ExamAttempt::where('student_id', $studentId)
            ->where('exam_session_id', $session->id)
            ->first();

        if ($existingAttempt) {
            if ($existingAttempt->status === ExamAttempt::STATUS_SUBMITTED || $existingAttempt->status === ExamAttempt::STATUS_AUTO_SUBMITTED) {
                return back()->with('error', 'Bạn đã nộp bài thi cho ca này rồi, không thể vào thi lại!');
            }
            // Nếu bài thi đang dở dang thì tiếp tục
            return redirect()->route('student.exams.take', $existingAttempt->id);
        }

        // Tạo attempt mới
        $attempt = ExamAttempt::create([
            'exam_id' => $exam->id,
            'exam_session_id' => $session->id,
            'exam_room_id' => $candidate->exam_room_id,
            'student_id' => $studentId,
            'started_at' => now(),
            'status' => ExamAttempt::STATUS_IN_PROGRESS,
            'total_score' => 0,
            'client_ip' => request()->ip(),
            'is_published' => false,
        ]);

        // Cập nhật trạng thái điểm danh sang Đã xác nhận nếu chưa check in
        if ($candidate->check_in_status === ExamCandidate::CHECKIN_NOT) {
            $candidate->update([
                'check_in_status' => ExamCandidate::CHECKIN_OK,
                'check_in_at' => now(),
            ]);
        }

        ActivityLogger::log('start_exam_session', $attempt, "Sinh viên bắt đầu làm bài ca thi {$session->title}");

        return redirect()->route('student.exams.take', $attempt->id);
    }

    // Giao diện làm bài thi
    public function takeExam(ExamAttempt $exam_attempt)
    {
        // 1. Kiểm tra quyền sở hữu
        if ($exam_attempt->student_id != auth()->id()) {
            abort(403, 'Bạn không có quyền truy cập bài thi này.');
        }

        // 2. Không cho phép vào lại nếu đã nộp bài
        if (in_array($exam_attempt->status, [ExamAttempt::STATUS_SUBMITTED, ExamAttempt::STATUS_AUTO_SUBMITTED])) {
            return redirect()->route('student.exams.result', $exam_attempt->id)->with('info', 'Bài thi đã được nộp.');
        }

        $exam = $exam_attempt->exam;
        
        // 3. Kiểm soát thời gian ở BACKEND
        $durationInSeconds = $exam->duration_minutes * 60;
        $timeElapsed = now()->diffInSeconds(Carbon::parse($exam_attempt->started_at));
        $timeLeft = max(0, $durationInSeconds - $timeElapsed);

        // Hết thời gian -> Tự động nộp bài ở backend
        if ($timeLeft <= 0) {
            return $this->performSubmit($exam_attempt, request()->input('answers', []), true);
        }

        // 4. Bảo vệ đáp án: KHÔNG gửi is_correct xuống frontend
        // Load câu hỏi kèm các options đã ẩn cột `is_correct`
        $questions = $exam->questions()
            ->with(['options' => function($query) {
                $query->select('id', 'question_id', 'content'); // Tuyệt đối KHÔNG select is_correct!
            }])
            ->get();

        // 5. Khôi phục các câu trả lời đã lưu từ server (Autosave)
        $savedAnswers = $exam_attempt->studentAnswers()->pluck('question_option_id', 'question_id')->toArray();

        return view('student.take_exam', compact('exam_attempt', 'exam', 'questions', 'timeLeft', 'savedAnswers'));
    }

    // Nộp bài thi
    public function submitExam(Request $request, ExamAttempt $exam_attempt)
    {
        if ($exam_attempt->student_id != auth()->id() || in_array($exam_attempt->status, [ExamAttempt::STATUS_SUBMITTED, ExamAttempt::STATUS_AUTO_SUBMITTED])) {
            abort(403, 'Bài thi này đã nộp hoặc bạn không có quyền thao tác.');
        }

        return $this->performSubmit($exam_attempt, $request->input('answers', []), false);
    }

    // Logic tính điểm & hoàn thành bài thi ở backend
    private function performSubmit(ExamAttempt $exam_attempt, array $answers, bool $isAutoSubmit = false)
    {
        $exam = $exam_attempt->exam;
        $questions = $exam->questions;
        $totalQuestions = $questions->count();
        $correctCount = 0;

        DB::beginTransaction();
        try {
            foreach ($questions as $question) {
                // Ưu tiên câu trả lời gửi lên, nếu không có thì lấy câu đã autosave
                $selectedOptionId = $answers[$question->id] ?? null;
                if (!$selectedOptionId) {
                    $saved = $exam_attempt->studentAnswers()->where('question_id', $question->id)->first();
                    $selectedOptionId = $saved ? $saved->question_option_id : null;
                }

                $isCorrect = false;
                if ($selectedOptionId) {
                    $option = QuestionOption::where('id', $selectedOptionId)
                        ->where('question_id', $question->id)
                        ->first();
                    if ($option && $option->is_correct) {
                        $isCorrect = true;
                    }
                }

                StudentAnswer::updateOrCreate(
                    [
                        'exam_attempt_id' => $exam_attempt->id,
                        'question_id' => $question->id,
                    ],
                    [
                        'question_option_id' => $selectedOptionId,
                        'is_correct' => $isCorrect,
                    ]
                );

                if ($isCorrect) {
                    $correctCount++;
                }
            }

            // Tính điểm theo thang điểm 10 ở BACKEND
            $score = $totalQuestions > 0 ? round(($correctCount / $totalQuestions) * 10, 2) : 0;

            $exam_attempt->update([
                'completed_at' => now(),
                'total_score' => $score,
                'status' => $isAutoSubmit ? ExamAttempt::STATUS_AUTO_SUBMITTED : ExamAttempt::STATUS_SUBMITTED,
            ]);

            ActivityLogger::log('submit_exam', $exam_attempt, "Sinh viên nộp bài thi ({$correctCount}/{$totalQuestions} câu đúng, điểm: {$score})");
            DB::commit();

            return redirect()->route('student.exams.result', $exam_attempt->id)
                ->with('success', $isAutoSubmit ? 'Đã hết thời gian làm bài, hệ thống đã tự động nộp bài của bạn!' : 'Bạn đã hoàn thành và nộp bài thi thành công!');
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->with('error', 'Lỗi khi nộp bài: ' . $e->getMessage());
        }
    }

    // Auto save đáp án
    public function autosave(Request $request, ExamAttempt $exam_attempt)
    {
        if ($exam_attempt->student_id != auth()->id() || in_array($exam_attempt->status, [ExamAttempt::STATUS_SUBMITTED, ExamAttempt::STATUS_AUTO_SUBMITTED])) {
            return response()->json(['error' => 'Unauthorized or exam finished'], 403);
        }

        // Kiểm tra thời gian còn không
        $durationInSeconds = $exam_attempt->exam->duration_minutes * 60;
        $timeElapsed = now()->diffInSeconds(Carbon::parse($exam_attempt->started_at));
        if ($timeElapsed > $durationInSeconds + 30) { // 30s grace period for lag
            return response()->json(['error' => 'Time expired'], 400);
        }

        $question_id = $request->question_id;
        $option_id = $request->option_id;

        $option = QuestionOption::where('id', $option_id)->where('question_id', $question_id)->first();
        $isCorrect = $option ? (bool)$option->is_correct : false;

        StudentAnswer::updateOrCreate(
            [
                'exam_attempt_id' => $exam_attempt->id,
                'question_id' => $question_id,
            ],
            [
                'question_option_id' => $option_id,
                'is_correct' => $isCorrect,
            ]
        );

        return response()->json(['success' => true]);
    }

    // Ghi nhận cảnh báo gian lận (chuyển tab)
    public function cheat(ExamAttempt $exam_attempt)
    {
        if ($exam_attempt->student_id != auth()->id() || in_array($exam_attempt->status, [ExamAttempt::STATUS_SUBMITTED, ExamAttempt::STATUS_AUTO_SUBMITTED])) {
            return response()->json(['error' => 'Unauthorized'], 403);
        }

        $exam_attempt->increment('cheat_count');

        ActivityLogger::log('tab_switch_warning', $exam_attempt, "Sinh viên chuyển tab lần thứ {$exam_attempt->cheat_count}");

        return response()->json(['success' => true, 'cheat_count' => $exam_attempt->cheat_count]);
    }

    // Xem kết quả thi
    public function result(ExamAttempt $exam_attempt)
    {
        if ($exam_attempt->student_id != auth()->id()) {
            abort(403);
        }

        $isPublished = $exam_attempt->isScorePublished();
        $exam_attempt->load(['exam.subject', 'session', 'regradeRequest']);

        if ($isPublished) {
            $exam_attempt->load(['exam.questions.options', 'studentAnswers']);
        }

        return view('student.result', compact('exam_attempt', 'isPublished'));
    }

    // Gửi yêu cầu phúc khảo
    public function storeRegrade(Request $request, ExamAttempt $exam_attempt)
    {
        if ($exam_attempt->student_id != auth()->id()) {
            abort(403);
        }

        if (!$exam_attempt->isScorePublished()) {
            return back()->with('error', 'Chỉ có thể gửi đơn phúc khảo sau khi điểm thi đã được công bố chính thức!');
        }

        if ($exam_attempt->regradeRequest) {
            return back()->with('error', 'Bạn đã gửi đơn phúc khảo cho bài thi này rồi!');
        }

        $request->validate([
            'reason' => 'required|string|min:10|max:1000',
        ]);

        $regrade = RegradeRequest::create([
            'student_id' => auth()->id(),
            'exam_attempt_id' => $exam_attempt->id,
            'subject_id' => $exam_attempt->exam->subject_id,
            'reason' => $request->reason,
            'status' => RegradeRequest::STATUS_PENDING,
            'old_score' => $exam_attempt->total_score,
        ]);

        ActivityLogger::log('create_regrade_request', $regrade, "Sinh viên nộp đơn phúc khảo môn {$exam_attempt->exam->subject->name}");

        return back()->with('success', 'Đã gửi yêu cầu phúc khảo thành công! Phòng Đào tạo sẽ xem xét và phản hồi cho bạn.');
    }

    // Thi thử / Luyện tập
    public function startPractice(Request $request, Subject $subject)
    {
        $questionsCount = Question::where('subject_id', $subject->id)->where('status', 'active')->count();
        if ($questionsCount === 0) {
            return back()->with('error', 'Môn học này hiện chưa có câu hỏi luyện tập nào!');
        }

        // Tạo đề thi thử
        $practiceExam = Exam::create([
            'title' => 'Bài luyện tập - ' . $subject->name,
            'code' => 'LT-' . strtoupper(\Illuminate\Support\Str::random(5)),
            'subject_id' => $subject->id,
            'duration_minutes' => 30,
            'total_points' => 10,
            'status' => Exam::STATUS_APPROVED,
            'is_practice' => true,
            'created_by' => auth()->id(),
        ]);

        $randomQuestions = Question::where('subject_id', $subject->id)
            ->where('status', 'active')
            ->inRandomOrder()
            ->take(min(15, $questionsCount))
            ->pluck('id');

        $practiceExam->questions()->sync($randomQuestions);

        $attempt = ExamAttempt::create([
            'exam_id' => $practiceExam->id,
            'student_id' => auth()->id(),
            'started_at' => now(),
            'status' => ExamAttempt::STATUS_IN_PROGRESS,
            'total_score' => 0,
            'is_published' => true, // Luyện tập thì tự động hiển thị kết quả ngay sau khi nộp
        ]);

        return redirect()->route('student.exams.take', $attempt->id);
    }
}
