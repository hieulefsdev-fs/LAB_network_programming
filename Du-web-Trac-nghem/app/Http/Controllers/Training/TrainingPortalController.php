<?php

namespace App\Http\Controllers\Training;

use App\Http\Controllers\Controller;
use App\Models\ExamSession;
use App\Models\ExamAttempt;
use App\Models\ExaminationPeriod;
use App\Models\Subject;
use App\Models\RegradeRequest;
use App\Models\Notification;
use App\Services\ActivityLogger;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class TrainingPortalController extends Controller
{
    public function dashboard()
    {
        $stats = [
            'finished_sessions' => ExamSession::where('status', ExamSession::STATUS_FINISHED)->count(),
            'unpublish_sessions' => ExamSession::where('status', ExamSession::STATUS_FINISHED)
                ->where('is_scores_published', false)
                ->count(),
            'total_graded_attempts' => ExamAttempt::where('status', 'submitted')->count(),
            'pending_regrades' => RegradeRequest::where('status', RegradeRequest::STATUS_PENDING)->count(),
        ];

        $sessionsToPublish = ExamSession::where('status', ExamSession::STATUS_FINISHED)
            ->where('is_scores_published', false)
            ->with(['subject', 'exam', 'attempts'])
            ->latest()
            ->take(5)
            ->get();

        $pendingRegrades = RegradeRequest::where('status', RegradeRequest::STATUS_PENDING)
            ->with(['student', 'subject', 'examAttempt'])
            ->latest()
            ->take(5)
            ->get();

        return view('training.dashboard', compact('stats', 'sessionsToPublish', 'pendingRegrades'));
    }

    public function sessions(Request $request)
    {
        $query = ExamSession::with(['subject', 'period', 'exam', 'candidates', 'attempts'])
            ->latest();

        if ($request->filled('subject_id')) {
            $query->where('subject_id', $request->subject_id);
        }

        if ($request->filled('status')) {
            $query->where('status', $request->status);
        }

        if ($request->filled('is_published')) {
            $query->where('is_scores_published', $request->boolean('is_published'));
        }

        $sessions = $query->paginate(12)->withQueryString();
        $subjects = Subject::all();

        return view('training.sessions.index', compact('sessions', 'subjects'));
    }

    // Xem chi tiết bảng điểm và thống kê của 1 ca thi
    public function sessionScores(ExamSession $session)
    {
        $session->load(['subject.major.faculty', 'exam.questions', 'candidates.student', 'candidates.room']);

        $attempts = ExamAttempt::where('exam_session_id', $session->id)
            ->with('student')
            ->orderBy('total_score', 'desc')
            ->get();

        $totalCandidates = $session->candidates->count();
        $attendedCandidates = $attempts->count();
        $absentCandidates = max(0, $totalCandidates - $attendedCandidates);

        $scores = $attempts->pluck('total_score');
        $avgScore = $scores->count() > 0 ? round($scores->avg(), 2) : 0;
        $maxScore = $scores->count() > 0 ? $scores->max() : 0;
        $minScore = $scores->count() > 0 ? $scores->min() : 0;

        $passedCount = $scores->filter(fn($s) => $s >= 5.0)->count();
        $failedCount = $attendedCandidates - $passedCount;
        $passRate = $attendedCandidates > 0 ? round(($passedCount / $attendedCandidates) * 100, 1) : 0;

        // Phổ điểm (0-3, 3-5, 5-7, 7-8.5, 8.5-10)
        $scoreDistribution = [
            'under_3' => $scores->filter(fn($s) => $s < 3.0)->count(),
            'from_3_to_5' => $scores->filter(fn($s) => $s >= 3.0 && $s < 5.0)->count(),
            'from_5_to_7' => $scores->filter(fn($s) => $s >= 5.0 && $s < 7.0)->count(),
            'from_7_to_85' => $scores->filter(fn($s) => $s >= 7.0 && $s < 8.5)->count(),
            'above_85' => $scores->filter(fn($s) => $s >= 8.5)->count(),
        ];

        return view('training.sessions.scores', compact(
            'session',
            'attempts',
            'totalCandidates',
            'attendedCandidates',
            'absentCandidates',
            'avgScore',
            'maxScore',
            'minScore',
            'passedCount',
            'failedCount',
            'passRate',
            'scoreDistribution'
        ));
    }

    // Công bố điểm hoặc Hủy công bố điểm
    public function togglePublish(Request $request, ExamSession $session)
    {
        $newStatus = !$session->is_scores_published;

        $session->update([
            'is_scores_published' => $newStatus,
            'published_at' => $newStatus ? now() : null,
        ]);

        // Cập nhật trạng thái published cho toàn bộ bài thi thuộc ca này
        ExamAttempt::where('exam_session_id', $session->id)->update([
            'is_published' => $newStatus,
        ]);

        if ($newStatus) {
            // Gửi thông báo đến toàn bộ thí sinh trong ca thi
            foreach ($session->candidates as $candidate) {
                Notification::create([
                    'user_id' => $candidate->student_id,
                    'title' => 'Công bố điểm thi',
                    'content' => "Phòng Đào tạo đã công bố điểm thi môn [{$session->subject->name}] (Ca: {$session->title}). Bạn có thể xem kết quả ngay bây giờ.",
                    'type' => 'success',
                    'link' => route('student.dashboard'),
                ]);
            }
        }

        $actionText = $newStatus ? 'Công bố điểm thi' : 'Thu hồi công bố điểm';
        ActivityLogger::log('publish_scores', $session, "{$actionText} cho ca thi: {$session->title}");

        return back()->with('success', "Đã " . ($newStatus ? "công bố điểm thi chính thức!" : "thu hồi công bố điểm!"));
    }

    // Danh sách & Xử lý đơn phúc khảo
    public function regradeRequests(Request $request)
    {
        $query = RegradeRequest::with(['student', 'subject', 'examAttempt.session', 'reviewer'])->latest();

        if ($request->filled('status')) {
            $query->where('status', $request->status);
        }

        $requests = $query->paginate(15)->withQueryString();

        return view('training.regrades.index', compact('requests'));
    }

    public function showRegrade(RegradeRequest $regrade)
    {
        $regrade->load(['student', 'subject', 'examAttempt.exam.questions.options', 'examAttempt.studentAnswers']);
        return view('training.regrades.show', compact('regrade'));
    }

    public function updateRegrade(Request $request, RegradeRequest $regrade)
    {
        $request->validate([
            'status' => 'required|in:PENDING,PROCESSING,ACCEPTED,REJECTED,COMPLETED',
            'new_score' => 'nullable|numeric|min:0|max:10',
            'response_note' => 'required|string',
        ]);

        DB::beginTransaction();
        try {
            $oldScore = $regrade->examAttempt->total_score;
            $newScore = $request->filled('new_score') ? $request->new_score : $oldScore;

            $regrade->update([
                'status' => $request->status,
                'old_score' => $oldScore,
                'new_score' => $newScore,
                'response_note' => $request->response_note,
                'reviewed_by' => auth()->id(),
            ]);

            // Nếu đơn được ACCEPTED hoặc COMPLETED và có điểm mới khác điểm cũ
            if (in_array($request->status, [RegradeRequest::STATUS_ACCEPTED, RegradeRequest::STATUS_COMPLETED]) && $request->filled('new_score')) {
                $regrade->examAttempt->update([
                    'total_score' => $newScore,
                ]);
            }

            // Gửi thông báo kết quả phúc khảo về cho Sinh viên
            Notification::create([
                'user_id' => $regrade->student_id,
                'title' => 'Kết quả xử lý đơn phúc khảo',
                'content' => "Phòng Đào tạo đã xử lý đơn phúc khảo môn [{$regrade->subject->name}]. Trạng thái: {$regrade->status}. Phản hồi: {$request->response_note}",
                'type' => 'info',
                'link' => route('student.dashboard'),
            ]);

            ActivityLogger::log('process_regrade_request', $regrade, "Xử lý đơn phúc khảo sinh viên {$regrade->student->name} - Môn {$regrade->subject->name}");
            DB::commit();

            return redirect()->route('training.regrades.index')->with('success', 'Đã cập nhật kết quả xử lý phúc khảo thành công!');
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->with('error', 'Lỗi khi xử lý phúc khảo: ' . $e->getMessage());
        }
    }
}
