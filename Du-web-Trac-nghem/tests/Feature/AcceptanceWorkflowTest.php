<?php

namespace Tests\Feature;

use Tests\TestCase;
use App\Models\User;
use App\Models\Faculty;
use App\Models\Subject;
use App\Models\ExamRoom;
use App\Models\Question;
use App\Models\QuestionOption;
use App\Models\Exam;
use App\Models\ExaminationPeriod;
use App\Models\ExamSession;
use App\Models\ExamSessionRoom;
use App\Models\ExamCandidate;
use App\Models\ExamAttempt;
use App\Models\StudentAnswer;
use App\Models\RegradeRequest;
use App\Models\InvigilatorAssignment;
use Carbon\Carbon;
use Illuminate\Support\Facades\Route;

class AcceptanceWorkflowTest extends TestCase
{
    /**
     * TEST TOÀN BỘ 20 KỊCH BẢN CHẤP NHẬN THEO ĐÚNG TIÊU CHUẨN MỤC XXII
     */
    public function test_complete_20_step_university_examination_workflow()
    {
        // -------------------------------------------------------------
        // KHỞI TẠO TÀI KHOẢN VÀ THỰC THỂ TƯƠNG ỨNG VỚI 8 ROLES
        // -------------------------------------------------------------
        $teacher = User::where('role', User::ROLE_TEACHER)->first();
        $manager = User::where('role', User::ROLE_MANAGER)->first();
        $examination = User::where('role', User::ROLE_EXAMINATION)->first();
        $faculty = User::where('role', User::ROLE_FACULTY)->first();
        $invigilator = User::where('role', User::ROLE_INVIGILATOR)->first();
        $student = User::where('role', User::ROLE_STUDENT)->first();
        $training = User::where('role', User::ROLE_TRAINING)->first();
        $admin = User::where('role', User::ROLE_ADMIN)->first();

        $this->assertNotNull($teacher, 'Tài khoản Giảng viên phải tồn tại');
        $this->assertNotNull($manager, 'Tài khoản Phòng Quản lý phải tồn tại');
        $this->assertNotNull($examination, 'Tài khoản Phòng Khảo thí phải tồn tại');
        $this->assertNotNull($faculty, 'Tài khoản Khoa phải tồn tại');
        $this->assertNotNull($invigilator, 'Tài khoản Giám sát phải tồn tại');
        $this->assertNotNull($student, 'Tài khoản Sinh viên phải tồn tại');
        $this->assertNotNull($training, 'Tài khoản Phòng Đào tạo phải tồn tại');
        $this->assertNotNull($admin, 'Tài khoản Admin phải tồn tại');

        $subject = Subject::first();
        $room = ExamRoom::first();

        // -------------------------------------------------------------
        // TEST 1: Giảng viên tạo câu hỏi -> tạo đề -> gửi Phòng Quản lý
        // -------------------------------------------------------------
        $qRes = $this->actingAs($teacher)->post(route('questions.store'), [
            'subject_id' => $subject->id,
            'content' => 'Kiểm thử câu hỏi quy trình kiến trúc số ' . uniqid(),
            'difficulty' => 'medium',
            'explanation' => 'Giải thích đáp án chuẩn mực kỹ thuật',
            'options' => [
                'Đáp án A (Chính xác)',
                'Đáp án B (Không chính xác)',
                'Đáp án C (Không chính xác)',
                'Đáp án D (Không chính xác)',
            ],
            'correct_option' => 0,
        ]);
        $qRes->assertRedirect(route('questions.index'));
        $createdQuestion = Question::where('created_by', $teacher->id)->latest()->first();
        $this->assertNotNull($createdQuestion);
        $this->assertEquals(4, $createdQuestion->options()->count());

        // Giảng viên tạo đề thi
        $examRes = $this->actingAs($teacher)->post(route('exams.store'), [
            'title' => 'Đề thi Kết thúc học phần Kiểm thử ' . uniqid(),
            'code' => 'EX-TEST-' . rand(1000, 9999),
            'subject_id' => $subject->id,
            'duration_minutes' => 60,
            'total_points' => 10,
        ]);
        $exam = Exam::where('created_by', $teacher->id)->latest()->first();
        $this->assertNotNull($exam);
        $this->assertEquals(Exam::STATUS_DRAFT, $exam->status);

        // Giảng viên gắn câu hỏi vào đề
        $this->actingAs($teacher)->post(route('exams.store_questions', $exam->id), [
            'questions' => [$createdQuestion->id]
        ]);
        $this->assertEquals(1, $exam->questions()->count());

        // Giảng viên gửi đề sang Phòng Quản lý
        $submitRes = $this->actingAs($teacher)->post(route('exams.submit_review', $exam->id));
        $submitRes->assertRedirect();
        $exam->refresh();
        $this->assertEquals(Exam::STATUS_SUBMITTED, $exam->status);

        // -------------------------------------------------------------
        // TEST 2: Phòng Quản lý xem đề -> yêu cầu chỉnh sửa
        // -------------------------------------------------------------
        $managerView = $this->actingAs($manager)->get(route('manager.exams.show', $exam->id));
        $managerView->assertStatus(200);

        $rejectRes = $this->actingAs($manager)->post(route('manager.exams.request_revision', $exam->id), [
            'review_feedback' => 'Yêu cầu giảng viên rà soát lại ma trận độ khó câu hỏi.',
        ]);
        $rejectRes->assertRedirect(route('manager.exams.index'));
        $exam->refresh();
        $this->assertEquals(Exam::STATUS_NEED_REVISION, $exam->status);
        $this->assertEquals('Yêu cầu giảng viên rà soát lại ma trận độ khó câu hỏi.', $exam->review_feedback);

        // -------------------------------------------------------------
        // TEST 3: Giảng viên nhận phản hồi -> sửa -> nộp lại
        // -------------------------------------------------------------
        $reviseView = $this->actingAs($teacher)->get(route('exams.revise', $exam->id));
        $reviseView->assertStatus(200);
        $reviseView->assertSee('Yêu cầu giảng viên rà soát lại ma trận độ khó câu hỏi.');

        $resubmitRes = $this->actingAs($teacher)->post(route('exams.submit_review', $exam->id));
        $resubmitRes->assertRedirect();
        $exam->refresh();
        $this->assertEquals(Exam::STATUS_SUBMITTED, $exam->status);
        $this->assertGreaterThanOrEqual(2, $exam->version);

        // -------------------------------------------------------------
        // TEST 4: Phòng Quản lý duyệt đề thi
        // -------------------------------------------------------------
        $approveRes = $this->actingAs($manager)->post(route('manager.exams.approve', $exam->id));
        $approveRes->assertRedirect();
        $exam->refresh();
        $this->assertEquals(Exam::STATUS_APPROVED, $exam->status);

        // -------------------------------------------------------------
        // TEST 5: Phòng Khảo thí tạo kỳ thi -> tạo ca -> chọn phòng -> gắn đề vừa duyệt
        // -------------------------------------------------------------
        $periodRes = $this->actingAs($examination)->post(route('examination.periods.store'), [
            'name' => 'Kỳ thi Tự Động Toàn Trường ' . uniqid(),
            'semester' => '1',
            'academic_year' => '2026-2027',
            'status' => 'ongoing',
        ]);
        $period = ExaminationPeriod::latest()->first();
        $this->assertNotNull($period);

        $sessionRes = $this->actingAs($examination)->post(route('examination.sessions.store'), [
            'examination_period_id' => $period->id,
            'subject_id' => $subject->id,
            'title' => 'Ca Thi Đợt 1 - ' . uniqid(),
            'session_date' => Carbon::today()->toDateString(),
            'start_time' => Carbon::now()->subMinutes(10)->format('H:i'),
            'end_time' => Carbon::now()->addMinutes(50)->format('H:i'),
            'duration_minutes' => 60,
            'exam_id' => $exam->id,
            'rooms' => [$room->id],
        ]);
        $session = ExamSession::latest()->first();
        $this->assertNotNull($session);
        $this->assertEquals($exam->id, $session->exam_id);
        
        // Mở ca thi để sinh viên có thể vào thi đúng giờ
        $session->update(['status' => ExamSession::STATUS_IN_PROGRESS]);

        // -------------------------------------------------------------
        // TEST 6: Khoa phân công người coi thi (Có chống trùng lịch)
        // -------------------------------------------------------------
        // Tạo trước 1 ca thi khác cùng ngày và trùng giờ với $invigilator
        $otherConflictingSession = ExamSession::create([
            'examination_period_id' => $period->id,
            'subject_id' => $subject->id,
            'title' => 'Ca Thi Trùng Giờ - ' . uniqid(),
            'session_date' => Carbon::today()->toDateString(),
            'start_time' => Carbon::now()->subMinutes(5)->format('H:i'),
            'end_time' => Carbon::now()->addMinutes(55)->format('H:i'),
            'duration_minutes' => 60,
            'exam_id' => $exam->id,
            'status' => ExamSession::STATUS_SCHEDULED,
        ]);
        InvigilatorAssignment::create([
            'exam_session_id' => $otherConflictingSession->id,
            'exam_room_id' => $room->id,
            'user_id' => $invigilator->id,
            'role_type' => 'invigilator',
            'assigned_by' => $faculty->id,
            'status' => 'assigned',
        ]);

        // 6a. Kiểm tra chống phân công trùng lịch: $invigilator đã có ca khác cùng giờ
        $conflictRes = $this->actingAs($faculty)->post(route('faculty.sessions.store_assignment', $session->id), [
            'exam_room_id' => $room->id,
            'user_id' => $invigilator->id,
            'role_type' => 'invigilator',
        ]);
        $conflictRes->assertSessionHas('error'); // Bị chặn do trùng ca thi cùng giờ

        // 6b. Phân công cán bộ giám sát thi chưa bị trùng lịch -> Thành công
        $proctor = User::create([
            'name' => 'Giám Sát Viên Kiểm Thử ' . rand(100, 999),
            'email' => 'proctor_' . uniqid() . '@dau.edu.vn',
            'role' => User::ROLE_INVIGILATOR,
            'password' => \Illuminate\Support\Facades\Hash::make('password123'),
            'status' => 'active',
        ]);

        $assignRes = $this->actingAs($faculty)->post(route('faculty.sessions.store_assignment', $session->id), [
            'exam_room_id' => $room->id,
            'user_id' => $proctor->id,
            'role_type' => 'invigilator',
        ]);
        $assignRes->assertRedirect();
        $assignRes->assertSessionHasNoErrors();
        $assignment = InvigilatorAssignment::where('exam_session_id', $session->id)
            ->where('user_id', $proctor->id)
            ->first();
        $this->assertNotNull($assignment);

        // -------------------------------------------------------------
        // TEST 7: Giám sát đăng nhập -> thấy đúng ca mình được phân công
        // -------------------------------------------------------------
        $invigRes = $this->actingAs($proctor)->get(route('invigilator.sessions.index'));
        $invigRes->assertStatus(200);
        $invigRes->assertSee($session->title);

        // -------------------------------------------------------------
        // TEST 8: Sinh viên đăng nhập -> thấy đúng lịch thi
        // -------------------------------------------------------------
        ExamCandidate::create([
            'exam_session_id' => $session->id,
            'exam_room_id' => $room->id,
            'student_id' => $student->id,
            'seat_number' => 'S-99',
            'check_in_status' => 'not_checked_in',
        ]);

        $stuDashboard = $this->actingAs($student)->get(route('student.dashboard'));
        $stuDashboard->assertStatus(200);
        $stuDashboard->assertSee($session->title);

        // -------------------------------------------------------------
        // TEST 9: Sinh viên vào trước giờ -> hệ thống không cho thi
        // -------------------------------------------------------------
        $futureSession = ExamSession::create([
            'examination_period_id' => $period->id,
            'subject_id' => $subject->id,
            'title' => 'Ca Thi Ngày Mai Chưa Diễn Ra',
            'session_date' => Carbon::tomorrow()->toDateString(),
            'start_time' => '15:00:00',
            'end_time' => '16:00:00',
            'duration_minutes' => 60,
            'status' => ExamSession::STATUS_SCHEDULED,
        ]);
        ExamCandidate::create([
            'exam_session_id' => $futureSession->id,
            'student_id' => $student->id,
            'check_in_status' => 'not_checked_in',
        ]);

        $earlyAttemptRes = $this->actingAs($student)->post(route('student.sessions.start', $futureSession->id));
        $earlyAttemptRes->assertSessionHas('error');

        // -------------------------------------------------------------
        // TEST 10: Đến giờ thi -> sinh viên vào được
        // -------------------------------------------------------------
        $startRes = $this->actingAs($student)->post(route('student.sessions.start', $session->id));
        $startRes->assertRedirect();

        $attempt = ExamAttempt::where('exam_session_id', $session->id)
            ->where('student_id', $student->id)
            ->first();
        $this->assertNotNull($attempt);
        $this->assertEquals(ExamAttempt::STATUS_IN_PROGRESS, $attempt->status);

        // -------------------------------------------------------------
        // TEST 11: Sinh viên chọn đáp án -> reload trình duyệt -> đáp án vẫn còn
        // -------------------------------------------------------------
        $correctOpt = $createdQuestion->options()->where('is_correct', true)->first();
        $autosaveRes = $this->actingAs($student)->post(route('student.exams.autosave', $attempt->id), [
            'question_id' => $createdQuestion->id,
            'option_id' => $correctOpt->id,
        ]);
        $autosaveRes->assertJson(['success' => true]);

        $savedAns = StudentAnswer::where('exam_attempt_id', $attempt->id)
            ->where('question_id', $createdQuestion->id)
            ->first();
        $this->assertNotNull($savedAns);
        $this->assertEquals($correctOpt->id, $savedAns->question_option_id);

        // -------------------------------------------------------------
        // TEST 12: Hết giờ -> hệ thống tự động nộp bài ở backend
        // -------------------------------------------------------------
        $attempt->update(['started_at' => Carbon::now()->subHours(3)]); // Đã hết giờ
        $takeAfterExpired = $this->actingAs($student)->get(route('student.exams.take', $attempt->id));
        $takeAfterExpired->assertRedirect(route('student.exams.result', $attempt->id));

        $attempt->refresh();
        $this->assertTrue(in_array($attempt->status, [ExamAttempt::STATUS_SUBMITTED, ExamAttempt::STATUS_AUTO_SUBMITTED]));
        $this->assertNotNull($attempt->completed_at);
        $this->assertEquals(10.0, (float)$attempt->total_score); // Điểm tính toán chính xác

        // -------------------------------------------------------------
        // TEST 13: Sinh viên cố sửa bài sau khi nộp -> server từ chối
        // -------------------------------------------------------------
        $tamperRes = $this->actingAs($student)->post(route('student.exams.autosave', $attempt->id), [
            'question_id' => $createdQuestion->id,
            'option_id' => $correctOpt->id,
        ]);
        $tamperRes->assertStatus(403);

        // -------------------------------------------------------------
        // TEST 14: Phòng Đào tạo nhận kết quả -> điểm chưa công bố
        // -------------------------------------------------------------
        $session->refresh();
        $this->assertFalse((bool)$session->is_scores_published);

        // -------------------------------------------------------------
        // TEST 15: Sinh viên vào kết quả -> chưa nhìn thấy điểm
        // -------------------------------------------------------------
        $resViewUnpub = $this->actingAs($student)->get(route('student.exams.result', $attempt->id));
        $resViewUnpub->assertStatus(200);
        $resViewUnpub->assertSee('Điểm thi đang chờ Phòng Đào tạo công bố');
        $resViewUnpub->assertDontSee('Điểm số chính thức của bạn');

        // -------------------------------------------------------------
        // TEST 16: Phòng Đào tạo công bố điểm
        // -------------------------------------------------------------
        $publishRes = $this->actingAs($training)->post(route('training.sessions.toggle_publish', $session->id));
        $publishRes->assertRedirect();
        $session->refresh();
        $this->assertTrue((bool)$session->is_scores_published);

        // -------------------------------------------------------------
        // TEST 17: Sinh viên xem được điểm sau khi công bố
        // -------------------------------------------------------------
        $resViewPub = $this->actingAs($student)->get(route('student.exams.result', $attempt->id));
        $resViewPub->assertStatus(200);
        $resViewPub->assertSee('Điểm số chính thức của bạn');
        $resViewPub->assertSee('Chi Tiết Bài Làm');

        // -------------------------------------------------------------
        // TEST 18: Sinh viên gửi phúc khảo -> Phòng Đào tạo xử lý
        // -------------------------------------------------------------
        $regradePost = $this->actingAs($student)->post(route('student.exams.regrade', $attempt->id), [
            'reason' => 'Đề nghị xem xét lại câu hỏi do có phương án gây tranh luận học thuật.',
        ]);
        $regradePost->assertSessionHas('success');

        $regrade = RegradeRequest::where('exam_attempt_id', $attempt->id)->first();
        $this->assertNotNull($regrade);
        $this->assertEquals(RegradeRequest::STATUS_PENDING, $regrade->status);

        $trainingProcess = $this->actingAs($training)->post(route('training.regrades.update', $regrade->id), [
            'status' => RegradeRequest::STATUS_ACCEPTED,
            'new_score' => 10.0,
            'response_note' => 'Hội đồng chuyên môn chấp thuận kết quả phúc khảo của sinh viên.',
        ]);
        $trainingProcess->assertRedirect(route('training.regrades.index'));

        $regrade->refresh();
        $this->assertEquals(RegradeRequest::STATUS_ACCEPTED, $regrade->status);

        // -------------------------------------------------------------
        // TEST 19: Sinh viên truy cập URL admin -> nhận 403 Forbidden
        // -------------------------------------------------------------
        $forbiddenRes1 = $this->actingAs($student)->get('/admin/dashboard');
        $forbiddenRes1->assertStatus(403);

        $forbiddenRes2 = $this->actingAs($student)->get('/admin/users');
        $forbiddenRes2->assertStatus(403);

        // -------------------------------------------------------------
        // TEST 20: Admin không có chức năng nghiệp vụ tạo lịch thi thay Phòng Khảo thí
        // -------------------------------------------------------------
        $this->assertFalse(Route::has('admin.sessions.create'), 'Admin không được có route tạo ca thi');
        $this->assertFalse(Route::has('admin.periods.create'), 'Admin không được có route tạo kỳ thi');
        $this->assertTrue(Route::has('examination.sessions.create'), 'Phòng Khảo thí có route tạo ca thi');
        $this->assertTrue(Route::has('examination.periods.create'), 'Phòng Khảo thí có route tạo kỳ thi');
    }
}
