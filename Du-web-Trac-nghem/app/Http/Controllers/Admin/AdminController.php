<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\User;
use App\Models\Faculty;
use App\Models\Major;
use App\Models\Subject;
use App\Models\ExamRoom;
use App\Models\ActivityLog;
use Illuminate\Http\Request;

class AdminController extends Controller
{
    public function dashboard()
    {
        $roleCounts = [
            'admin' => User::where('role', User::ROLE_ADMIN)->count(),
            'teacher' => User::where('role', User::ROLE_TEACHER)->count(),
            'manager' => User::where('role', User::ROLE_MANAGER)->count(),
            'examination' => User::where('role', User::ROLE_EXAMINATION)->count(),
            'faculty' => User::where('role', User::ROLE_FACULTY)->count(),
            'invigilator' => User::where('role', User::ROLE_INVIGILATOR)->count(),
            'student' => User::where('role', User::ROLE_STUDENT)->count(),
            'training' => User::where('role', User::ROLE_TRAINING)->count(),
        ];

        $stats = [
            'total_users' => User::count(),
            'total_faculties' => Faculty::count(),
            'total_majors' => Major::count(),
            'total_subjects' => Subject::count(),
            'total_rooms' => ExamRoom::count(),
            'active_users' => User::where('status', 'active')->count(),
            'locked_users' => User::where('status', 'locked')->count(),
        ];

        $recentLogs = ActivityLog::with('user')->latest()->take(10)->get();

        return view('admin.dashboard', compact('stats', 'roleCounts', 'recentLogs'));
    }
}
