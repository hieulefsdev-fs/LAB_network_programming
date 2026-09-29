<?php

namespace App\Http\Controllers\Teacher;

use App\Http\Controllers\Controller;
use App\Models\Exam;
use App\Models\Question;
use Illuminate\Http\Request;

class TeacherDashboardController extends Controller
{
    public function index()
    {
        $teacherId = auth()->id();

        $stats = [
            'total_questions' => Question::where('created_by', $teacherId)->count(),
            'total_exams' => Exam::where('created_by', $teacherId)->count(),
            'pending_exams' => Exam::where('created_by', $teacherId)
                ->whereIn('status', [Exam::STATUS_SUBMITTED, Exam::STATUS_REVIEWING])
                ->count(),
            'need_revision_exams' => Exam::where('created_by', $teacherId)
                ->where('status', Exam::STATUS_NEED_REVISION)
                ->count(),
            'approved_exams' => Exam::where('created_by', $teacherId)
                ->where('status', Exam::STATUS_APPROVED)
                ->count(),
        ];

        $recentExams = Exam::where('created_by', $teacherId)
            ->with(['subject', 'questions'])
            ->latest()
            ->take(5)
            ->get();

        $revisionAlerts = Exam::where('created_by', $teacherId)
            ->where('status', Exam::STATUS_NEED_REVISION)
            ->with('subject')
            ->get();

        return view('teacher.dashboard', compact('stats', 'recentExams', 'revisionAlerts'));
    }
}
