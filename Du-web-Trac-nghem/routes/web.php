<?php

use App\Http\Controllers\ProfileController;
use Illuminate\Support\Facades\Route;

/*
|--------------------------------------------------------------------------
| Web Routes
|--------------------------------------------------------------------------
*/

Route::get('/', function () {
    return redirect()->route('login');
});

// Điều hướng trang chủ theo đúng vai trò người dùng
Route::get('/dashboard', function () {
    if (auth()->check()) {
        $user = auth()->user();
        return redirect()->route($user->dashboard_route);
    }
    return redirect('/login');
})->middleware(['auth', 'verified'])->name('dashboard');

// ==========================================
// 1. GIẢNG VIÊN (TEACHER)
// ==========================================
Route::middleware(['auth', 'verified', 'role:teacher,admin'])->prefix('teacher')->group(function () {
    Route::get('/dashboard', [\App\Http\Controllers\Teacher\TeacherDashboardController::class, 'index'])->name('teacher.dashboard');

    // Ngân hàng câu hỏi
    Route::get('questions/sample-json', [\App\Http\Controllers\Teacher\QuestionController::class, 'sampleJson'])->name('questions.sample_json');
    Route::post('questions/import-json', [\App\Http\Controllers\Teacher\QuestionController::class, 'importJson'])->name('questions.import_json');
    Route::resource('questions', \App\Http\Controllers\Teacher\QuestionController::class);

    // Quản lý đề thi
    Route::resource('exams', \App\Http\Controllers\Teacher\ExamController::class);
    Route::get('exams/{exam}/build', [\App\Http\Controllers\Teacher\ExamController::class, 'build'])->name('exams.build');
    Route::post('exams/{exam}/build', [\App\Http\Controllers\Teacher\ExamController::class, 'storeQuestions'])->name('exams.store_questions');
    Route::post('exams/{exam}/submit-review', [\App\Http\Controllers\Teacher\ExamController::class, 'submitReview'])->name('exams.submit_review');
    Route::get('exams/{exam}/revise', [\App\Http\Controllers\Teacher\ExamController::class, 'revise'])->name('exams.revise');
    Route::get('exams/{exam}/results', [\App\Http\Controllers\Teacher\ExamController::class, 'results'])->name('exams.results');
    Route::get('exams/{exam}/export-csv', [\App\Http\Controllers\Teacher\ExamController::class, 'exportCsv'])->name('exams.export_csv');
});

// ==========================================
// 2. PHÒNG QUẢN LÝ (MANAGER)
// ==========================================
Route::middleware(['auth', 'verified', 'role:manager,admin'])->prefix('manager')->name('manager.')->group(function () {
    Route::get('/dashboard', [\App\Http\Controllers\Manager\ManagerController::class, 'dashboard'])->name('dashboard');
    Route::get('/exams', [\App\Http\Controllers\Manager\ManagerController::class, 'index'])->name('exams.index');
    Route::get('/exams/{exam}', [\App\Http\Controllers\Manager\ManagerController::class, 'show'])->name('exams.show');
    Route::post('/exams/{exam}/request-revision', [\App\Http\Controllers\Manager\ManagerController::class, 'requestRevision'])->name('exams.request_revision');
    Route::post('/exams/{exam}/approve', [\App\Http\Controllers\Manager\ManagerController::class, 'approve'])->name('exams.approve');
    Route::post('/exams/{exam}/shuffle', [\App\Http\Controllers\Manager\ManagerController::class, 'shuffle'])->name('exams.shuffle');
    Route::get('/approved-exams', [\App\Http\Controllers\Manager\ManagerController::class, 'approvedExams'])->name('approved_exams');
});

// ==========================================
// 3. PHÒNG KHẢO THÍ (EXAMINATION)
// ==========================================
Route::middleware(['auth', 'verified', 'role:examination,admin'])->prefix('examination')->name('examination.')->group(function () {
    Route::get('/dashboard', [\App\Http\Controllers\Examination\ExaminationDashboardController::class, 'index'])->name('dashboard');

    // Kỳ thi
    Route::resource('periods', \App\Http\Controllers\Examination\ExaminationPeriodController::class);

    // Phòng thi
    Route::resource('rooms', \App\Http\Controllers\Examination\ExamRoomController::class);

    // Ca thi
    Route::resource('sessions', \App\Http\Controllers\Examination\ExamSessionController::class);
    Route::get('sessions/{session}/candidates', [\App\Http\Controllers\Examination\ExamSessionController::class, 'candidateForm'])->name('sessions.candidates');
    Route::post('sessions/{session}/candidates', [\App\Http\Controllers\Examination\ExamSessionController::class, 'assignCandidates'])->name('sessions.assign_candidates');
    Route::delete('sessions/{session}/candidates/{candidate}', [\App\Http\Controllers\Examination\ExamSessionController::class, 'removeCandidate'])->name('sessions.remove_candidate');
    Route::post('sessions/{session}/status', [\App\Http\Controllers\Examination\ExamSessionController::class, 'updateStatus'])->name('sessions.update_status');
});

// ==========================================
// 4. KHOA (FACULTY)
// ==========================================
Route::middleware(['auth', 'verified', 'role:faculty,admin'])->prefix('faculty')->name('faculty.')->group(function () {
    Route::get('/dashboard', [\App\Http\Controllers\Faculty\FacultyPortalController::class, 'dashboard'])->name('dashboard');
    Route::get('/sessions', [\App\Http\Controllers\Faculty\FacultyPortalController::class, 'sessions'])->name('sessions.index');
    Route::get('/sessions/{session}/assign', [\App\Http\Controllers\Faculty\FacultyPortalController::class, 'showSession'])->name('sessions.assign');
    Route::post('/sessions/{session}/assign', [\App\Http\Controllers\Faculty\FacultyPortalController::class, 'assignInvigilator'])->name('sessions.store_assignment');
    Route::delete('/sessions/{session}/assignments/{assignment}', [\App\Http\Controllers\Faculty\FacultyPortalController::class, 'removeAssignment'])->name('sessions.remove_assignment');
    Route::get('/teachers/schedules', [\App\Http\Controllers\Faculty\FacultyPortalController::class, 'teacherSchedules'])->name('teachers.schedules');
});

// ==========================================
// 5. GIÁM SÁT THI (INVIGILATOR)
// ==========================================
Route::middleware(['auth', 'verified', 'role:invigilator,admin'])->prefix('invigilator')->name('invigilator.')->group(function () {
    Route::get('/dashboard', [\App\Http\Controllers\Invigilator\InvigilatorPortalController::class, 'dashboard'])->name('dashboard');
    Route::get('/sessions', [\App\Http\Controllers\Invigilator\InvigilatorPortalController::class, 'sessions'])->name('sessions.index');
    Route::get('/sessions/{session}/rooms/{room}/monitor', [\App\Http\Controllers\Invigilator\InvigilatorPortalController::class, 'monitor'])->name('sessions.monitor');
    Route::post('/candidates/{candidate}/checkin', [\App\Http\Controllers\Invigilator\InvigilatorPortalController::class, 'updateCheckIn'])->name('candidates.checkin');
    Route::post('/sessions/{session}/rooms/{room}/violation', [\App\Http\Controllers\Invigilator\InvigilatorPortalController::class, 'storeViolation'])->name('sessions.violation');
    Route::post('/sessions/{session}/rooms/{room}/incident', [\App\Http\Controllers\Invigilator\InvigilatorPortalController::class, 'storeIncident'])->name('sessions.incident');
});

// ==========================================
// 6. SINH VIÊN (STUDENT)
// ==========================================
Route::middleware(['auth', 'verified', 'role:student,admin'])->prefix('student')->name('student.')->group(function () {
    Route::get('/dashboard', [\App\Http\Controllers\StudentController::class, 'dashboard'])->name('dashboard');
    Route::post('/sessions/{session}/start', [\App\Http\Controllers\StudentController::class, 'startExam'])->name('sessions.start');
    Route::get('/exams/{exam_attempt}/take', [\App\Http\Controllers\StudentController::class, 'takeExam'])->name('exams.take');
    Route::post('/exams/{exam_attempt}/submit', [\App\Http\Controllers\StudentController::class, 'submitExam'])->name('exams.submit');
    Route::post('/exams/{exam_attempt}/autosave', [\App\Http\Controllers\StudentController::class, 'autosave'])->name('exams.autosave');
    Route::post('/exams/{exam_attempt}/cheat', [\App\Http\Controllers\StudentController::class, 'cheat'])->name('exams.cheat');
    Route::get('/exams/{exam_attempt}/result', [\App\Http\Controllers\StudentController::class, 'result'])->name('exams.result');
    Route::post('/exams/{exam_attempt}/regrade', [\App\Http\Controllers\StudentController::class, 'storeRegrade'])->name('exams.regrade');
    Route::post('/practice/{subject}/start', [\App\Http\Controllers\StudentController::class, 'startPractice'])->name('practice.start');
});

// ==========================================
// 7. PHÒNG ĐÀO TẠO (TRAINING)
// ==========================================
Route::middleware(['auth', 'verified', 'role:training,admin'])->prefix('training')->name('training.')->group(function () {
    Route::get('/dashboard', [\App\Http\Controllers\Training\TrainingPortalController::class, 'dashboard'])->name('dashboard');
    Route::get('/sessions', [\App\Http\Controllers\Training\TrainingPortalController::class, 'sessions'])->name('sessions.index');
    Route::get('/sessions/{session}/scores', [\App\Http\Controllers\Training\TrainingPortalController::class, 'sessionScores'])->name('sessions.scores');
    Route::post('/sessions/{session}/toggle-publish', [\App\Http\Controllers\Training\TrainingPortalController::class, 'togglePublish'])->name('sessions.toggle_publish');
    Route::get('/regrades', [\App\Http\Controllers\Training\TrainingPortalController::class, 'regradeRequests'])->name('regrades.index');
    Route::get('/regrades/{regrade}', [\App\Http\Controllers\Training\TrainingPortalController::class, 'showRegrade'])->name('regrades.show');
    Route::post('/regrades/{regrade}', [\App\Http\Controllers\Training\TrainingPortalController::class, 'updateRegrade'])->name('regrades.update');
});

// ==========================================
// 8. ADMIN HỆ THỐNG (ADMIN)
// ==========================================
Route::middleware(['auth', 'verified', 'role:admin'])->prefix('admin')->group(function () {
    Route::get('/dashboard', [\App\Http\Controllers\Admin\AdminController::class, 'dashboard'])->name('admin.dashboard');

    // Quản lý người dùng
    Route::resource('users', \App\Http\Controllers\Admin\UserController::class);
    Route::post('users/{user}/toggle-status', [\App\Http\Controllers\Admin\UserController::class, 'toggleStatus'])->name('users.toggle_status');
    Route::post('users/{user}/reset-password', [\App\Http\Controllers\Admin\UserController::class, 'resetPassword'])->name('users.reset_password');
    Route::post('users/import', [\App\Http\Controllers\Admin\UserController::class, 'import'])->name('users.import');

    // Cơ cấu tổ chức
    Route::resource('faculties', \App\Http\Controllers\Admin\FacultyController::class);
    Route::resource('majors', \App\Http\Controllers\Admin\MajorController::class);
    Route::resource('subjects', \App\Http\Controllers\Admin\SubjectController::class);

    // Nhật ký hệ thống (Activity Logs)
    Route::get('/logs', [\App\Http\Controllers\Admin\ActivityLogController::class, 'index'])->name('admin.logs.index');

    // Thông tin kỹ thuật & sao lưu (System & Backup)
    Route::get('/system', [\App\Http\Controllers\Admin\SystemController::class, 'index'])->name('admin.system.index');
    Route::post('/system/backup', [\App\Http\Controllers\Admin\SystemController::class, 'createBackup'])->name('admin.system.backup');
});

// Profile
Route::middleware('auth')->group(function () {
    Route::get('/profile', [ProfileController::class, 'edit'])->name('profile.edit');
    Route::patch('/profile', [ProfileController::class, 'update'])->name('profile.update');
    Route::delete('/profile', [ProfileController::class, 'destroy'])->name('profile.destroy');
});

require __DIR__.'/auth.php';
