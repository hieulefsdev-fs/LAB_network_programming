<?php

namespace App\Http\Controllers\Examination;

use App\Http\Controllers\Controller;
use App\Models\ExaminationPeriod;
use App\Models\ExamSession;
use App\Models\ExamRoom;
use App\Models\ExamCandidate;
use App\Models\ExamIncident;
use Carbon\Carbon;
use Illuminate\Http\Request;

class ExaminationDashboardController extends Controller
{
    public function index()
    {
        $today = Carbon::today()->toDateString();

        $stats = [
            'upcoming_periods' => ExaminationPeriod::where('end_date', '>=', $today)->count(),
            'today_sessions' => ExamSession::whereDate('session_date', $today)->count(),
            'active_rooms' => ExamRoom::where('status', 'available')->count(),
            'total_candidates' => ExamCandidate::count(),
            'total_incidents' => ExamIncident::where('status', 'open')->count(),
        ];

        $todaySessions = ExamSession::whereDate('session_date', $today)
            ->with(['subject', 'exam', 'rooms', 'candidates'])
            ->orderBy('start_time')
            ->get();

        $recentIncidents = ExamIncident::where('status', 'open')
            ->with(['session', 'room', 'reporter', 'student'])
            ->latest()
            ->take(5)
            ->get();

        $upcomingPeriods = ExaminationPeriod::latest()
            ->take(5)
            ->get();

        return view('examination.dashboard', compact('stats', 'todaySessions', 'recentIncidents', 'upcomingPeriods'));
    }
}
