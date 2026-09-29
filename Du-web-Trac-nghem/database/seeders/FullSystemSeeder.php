<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;
use App\Models\User;
use App\Models\Faculty;
use App\Models\Major;
use App\Models\Subject;
use App\Models\ExamRoom;
use App\Models\Question;
use App\Models\QuestionOption;
use App\Models\Exam;
use App\Models\ExaminationPeriod;
use App\Models\ExamSession;
use App\Models\ExamSessionRoom;
use App\Models\ExamCandidate;
use App\Models\InvigilatorAssignment;
use Carbon\Carbon;

class FullSystemSeeder extends Seeder
{
    public function run()
    {
        // 1. Chạy danh mục Khoa, Ngành, Môn học
        $this->call(DauSeeder::class);

        $facultyKT = Faculty::where('code', 'KT')->first();
        $subjectKT = Subject::where('code', 'AR101')->first() ?: Subject::first();

        // 2. Tạo 8 tài khoản mẫu chuẩn đại diện cho 8 nhóm đối tượng
        $users = [
            [
                'name' => 'Quản Trị Viên Kỹ Thuật (Admin)',
                'email' => 'admin@dau.edu.vn',
                'role' => User::ROLE_ADMIN,
                'code' => 'ADMIN01',
                'password' => Hash::make('password123'),
                'status' => 'active',
                'phone' => '0905111222',
            ],
            [
                'name' => 'ThS. KTS. Nguyễn Văn Hùng (Giảng Viên)',
                'email' => 'teacher@dau.edu.vn',
                'role' => User::ROLE_TEACHER,
                'code' => 'GV2026',
                'faculty_id' => $facultyKT ? $facultyKT->id : null,
                'password' => Hash::make('password123'),
                'status' => 'active',
                'phone' => '0905333444',
            ],
            [
                'name' => 'Chuyên viên Trần Thị Mai (Phòng Quản Lý)',
                'email' => 'manager@dau.edu.vn',
                'role' => User::ROLE_MANAGER,
                'code' => 'QL01',
                'password' => Hash::make('password123'),
                'status' => 'active',
                'phone' => '0905555666',
            ],
            [
                'name' => 'Cán bộ Khảo thí Lê Hoàng Nam (Phòng Khảo Thí)',
                'email' => 'examination@dau.edu.vn',
                'role' => User::ROLE_EXAMINATION,
                'code' => 'KT01',
                'password' => Hash::make('password123'),
                'status' => 'active',
                'phone' => '0905777888',
            ],
            [
                'name' => 'Ban Chủ Nhiệm Khoa Kiến Trúc (Khoa)',
                'email' => 'faculty@dau.edu.vn',
                'role' => User::ROLE_FACULTY,
                'code' => 'KHOA_KT',
                'faculty_id' => $facultyKT ? $facultyKT->id : null,
                'password' => Hash::make('password123'),
                'status' => 'active',
                'phone' => '0905999000',
            ],
            [
                'name' => 'Giám Sát Viên Phạm Minh Tuấn (Giám Sát Thi)',
                'email' => 'invigilator@dau.edu.vn',
                'role' => User::ROLE_INVIGILATOR,
                'code' => 'GS01',
                'faculty_id' => $facultyKT ? $facultyKT->id : null,
                'password' => Hash::make('password123'),
                'status' => 'active',
                'phone' => '0905123123',
            ],
            [
                'name' => 'Sinh Viên Đặng Thu Hà (Sinh Viên)',
                'email' => 'student@dau.edu.vn',
                'role' => User::ROLE_STUDENT,
                'code' => 'SV2026001',
                'faculty_id' => $facultyKT ? $facultyKT->id : null,
                'password' => Hash::make('password123'),
                'status' => 'active',
                'phone' => '0905456456',
            ],
            [
                'name' => 'Sinh Viên Nguyễn Quốc Bảo (Sinh Viên 2)',
                'email' => 'student2@dau.edu.vn',
                'role' => User::ROLE_STUDENT,
                'code' => 'SV2026002',
                'faculty_id' => $facultyKT ? $facultyKT->id : null,
                'password' => Hash::make('password123'),
                'status' => 'active',
                'phone' => '0905789789',
            ],
            [
                'name' => 'Trưởng Phòng Đào Tạo Vũ Đức Cường (Phòng Đào Tạo)',
                'email' => 'training@dau.edu.vn',
                'role' => User::ROLE_TRAINING,
                'code' => 'DT01',
                'password' => Hash::make('password123'),
                'status' => 'active',
                'phone' => '0905321321',
            ],
        ];

        foreach ($users as $userData) {
            User::updateOrCreate(['email' => $userData['email']], $userData);
        }

        $teacher = User::where('email', 'teacher@dau.edu.vn')->first();
        $student = User::where('email', 'student@dau.edu.vn')->first();
        $student2 = User::where('email', 'student2@dau.edu.vn')->first();
        $invigilator = User::where('email', 'invigilator@dau.edu.vn')->first();

        // 3. Tạo các phòng thi quy chuẩn
        $rooms = [
            ['code' => 'P.A101', 'name' => 'Phòng Máy A101 (Nhà A)', 'capacity' => 40, 'location' => 'Tầng 1 Nhà A', 'status' => 'available'],
            ['code' => 'P.A102', 'name' => 'Phòng Máy A102 (Nhà A)', 'capacity' => 35, 'location' => 'Tầng 1 Nhà A', 'status' => 'available'],
            ['code' => 'P.C301', 'name' => 'Hội trường C301 (Nhà C)', 'capacity' => 50, 'location' => 'Tầng 3 Nhà C', 'status' => 'available'],
            ['code' => 'P.K202', 'name' => 'Phòng Đồ Án K202 (Nhà K)', 'capacity' => 30, 'location' => 'Tầng 2 Nhà K', 'status' => 'available'],
        ];

        foreach ($rooms as $r) {
            ExamRoom::updateOrCreate(['code' => $r['code']], $r);
        }

        $roomA101 = ExamRoom::where('code', 'P.A101')->first();

        // 4. Tạo Ngân hàng câu hỏi trắc nghiệm Kiến Trúc
        $questionsData = [
            [
                'content' => 'Trong nguyên lý thiết kế kiến trúc nhiệt đới gió mùa, giải pháp che nắng nào sau đây là hiệu quả nhất cho mặt đứng hướng Tây?',
                'difficulty' => 'medium',
                'explanation' => 'Mặt đứng hướng Tây tiếp nhận bức xạ nhiệt lớn nhất vào buổi chiều với góc chiếu xiên, hệ lam chắn đứng hoặc hỗn hợp có khả năng xoay đổi góc là tối ưu nhất.',
                'options' => [
                    ['content' => 'Hệ lam chắn nắng đứng hoặc lam hỗn hợp có thể xoay đổi góc che', 'is_correct' => true],
                    ['content' => 'Sử dụng kính trắng trong suốt diện tích lớn', 'is_correct' => false],
                    ['content' => 'Đua ban công hẹp không có lam che', 'is_correct' => false],
                    ['content' => 'Sơn tường màu sẫm để hấp thụ nhiệt tối đa', 'is_correct' => false],
                ]
            ],
            [
                'content' => 'Thước Lỗ Ban trong kiến trúc truyền thống Đông Á và Việt Nam dùng để đo đạc yếu tố gì?',
                'difficulty' => 'easy',
                'explanation' => 'Thước Lỗ Ban dùng để đo kích thước thông thủy cửa, kích thước phủ bì và các cung cát hung trong xây dựng dân dụng truyền thống.',
                'options' => [
                    ['content' => 'Đo kích thước thông thủy cửa nẻo, bậc thang và đồ nội thất theo phong thủy', 'is_correct' => true],
                    ['content' => 'Tính toán lực cắt của dầm bê tông cốt thép', 'is_correct' => false],
                    ['content' => 'Đo đạc độ dốc san nền thoát nước', 'is_correct' => false],
                    ['content' => 'Xác định cấp bền chịu nén của gạch đất sét nung', 'is_correct' => false],
                ]
            ],
            [
                'content' => 'Tỷ lệ Vàng (Golden Ratio ~ 1.618) được kiến trúc sư Le Corbusier áp dụng phát triển thành hệ thống tỷ lệ kích thước nhân trắc học nào nổi tiếng?',
                'difficulty' => 'hard',
                'explanation' => 'Le Corbusier phát triển Modulor vào năm 1948, kết hợp tỷ lệ vàng và kích thước cơ thể con người làm quy chuẩn không gian kiến trúc hiện đại.',
                'options' => [
                    ['content' => 'Hệ Modulor (Modulor System)', 'is_correct' => true],
                    ['content' => 'Hệ quy chuẩn Neufert', 'is_correct' => false],
                    ['content' => 'Hệ thước đo Bauhaus', 'is_correct' => false],
                    ['content' => 'Hệ cột thức Doric Vitruvius', 'is_correct' => false],
                ]
            ],
            [
                'content' => 'Yếu tố cốt lõi nào quyết định giải pháp thông gió tự nhiên xuyên phòng (Cross-ventilation) trong công trình kiến trúc?',
                'difficulty' => 'medium',
                'explanation' => 'Thông gió xuyên phòng cần có sự chênh lệch áp suất gió giữa cửa đón gió và cửa thoát gió trên hai bề mặt khác nhau của công trình.',
                'options' => [
                    ['content' => 'Sự chênh lệch áp suất gió giữa cửa đón gió (áp suất dương) và cửa thoát gió (áp suất âm)', 'is_correct' => true],
                    ['content' => 'Chiều cao trần nhà vượt trên 10 mét', 'is_correct' => false],
                    ['content' => 'Đóng kín toàn bộ hệ thống cửa sổ ngoại vi', 'is_correct' => false],
                    ['content' => 'Sử dụng điều hòa trung tâm công suất lớn', 'is_correct' => false],
                ]
            ],
            [
                'content' => 'Trong đồ án quy hoạch tổng mặt bằng, hướng gió thịnh hành vào mùa hè tại miền Trung Việt Nam (Đà Nẵng) chủ yếu là hướng nào?',
                'difficulty' => 'easy',
                'explanation' => 'Gió mùa mùa hè tại khu vực miền Trung Việt Nam chủ yếu là gió Nam và Tây Nam (gió phơn khô nóng) xen kẽ gió Đông Nam ven biển.',
                'options' => [
                    ['content' => 'Gió mùa Tây Nam và gió Đông Nam thổi từ biển', 'is_correct' => true],
                    ['content' => 'Gió mùa Đông Bắc lạnh buốt', 'is_correct' => false],
                    ['content' => 'Gió Tây Bắc khô hanh', 'is_correct' => false],
                    ['content' => 'Gió Bắc từ lục địa', 'is_correct' => false],
                ]
            ],
        ];

        $createdQuestions = [];
        foreach ($questionsData as $qData) {
            $q = Question::firstOrCreate(
                ['content' => $qData['content']],
                [
                    'subject_id' => $subjectKT->id,
                    'created_by' => $teacher->id,
                    'difficulty' => $qData['difficulty'],
                    'explanation' => $qData['explanation'],
                    'status' => 'active',
                ]
            );

            if ($q->wasRecentlyCreated) {
                foreach ($qData['options'] as $opt) {
                    QuestionOption::create([
                        'question_id' => $q->id,
                        'content' => $opt['content'],
                        'is_correct' => $opt['is_correct'],
                    ]);
                }
            }
            $createdQuestions[] = $q->id;
        }

        // 5. Tạo Đề thi ĐÃ DUYỆT (APPROVED)
        $managerUser = User::where('role', User::ROLE_MANAGER)->first();
        $approvedExam = Exam::firstOrCreate(
            ['code' => 'EX-NLKT-01'],
            [
                'title' => 'Đề thi Kết thúc học phần: Nguyên lý Thiết kế Kiến trúc (Kỳ 1 2026)',
                'subject_id' => $subjectKT->id,
                'duration_minutes' => 60,
                'total_points' => 10,
                'status' => Exam::STATUS_APPROVED,
                'created_by' => $teacher->id,
                'submitted_at' => Carbon::now()->subDays(5),
                'approved_at' => Carbon::now()->subDays(3),
                'approved_by' => $managerUser ? $managerUser->id : null,
            ]
        );
        $approvedExam->questions()->sync($createdQuestions);

        // Tạo 1 đề thi đang SUBMITTED để test duyệt đề
        $submittedExam = Exam::firstOrCreate(
            ['code' => 'EX-LSKT-02'],
            [
                'title' => 'Đề thi Dự phòng: Lịch sử Kiến trúc Thế giới (Kỳ 1 2026)',
                'subject_id' => Subject::where('code', 'AR102')->first()->id ?? $subjectKT->id,
                'duration_minutes' => 45,
                'total_points' => 10,
                'status' => Exam::STATUS_SUBMITTED,
                'created_by' => $teacher->id,
                'submitted_at' => Carbon::now()->subHours(2),
            ]
        );
        $submittedExam->questions()->sync(array_slice($createdQuestions, 0, 3));

        // 6. Tạo Kỳ thi (ExaminationPeriod)
        $examUser = User::where('role', User::ROLE_EXAMINATION)->first();
        $period = ExaminationPeriod::firstOrCreate(
            ['name' => 'Kỳ thi Kết thúc học phần Học kỳ 1 Năm học 2026 - 2027'],
            [
                'semester' => '1',
                'academic_year' => '2026-2027',
                'start_date' => Carbon::today()->subDays(1),
                'end_date' => Carbon::today()->addDays(14),
                'status' => 'ongoing',
                'description' => 'Kỳ thi chính quy tập trung toàn trường',
                'created_by' => $examUser ? $examUser->id : null,
            ]
        );

        // 7. Tạo Ca thi (ExamSession)
        $session = ExamSession::firstOrCreate(
            [
                'examination_period_id' => $period->id,
                'subject_id' => $subjectKT->id,
                'title' => 'Ca 01 - Thi Trắc Nghiệm Môn Nguyên Lý Thiết Kế Kiến Trúc',
            ],
            [
                'exam_id' => $approvedExam->id,
                'session_date' => Carbon::today()->toDateString(),
                'start_time' => Carbon::now()->subMinutes(15)->format('H:i:s'), // Đang diễn ra để test
                'end_time' => Carbon::now()->addMinutes(45)->format('H:i:s'),
                'duration_minutes' => 60,
                'status' => ExamSession::STATUS_IN_PROGRESS,
                'is_scores_published' => false, // Chưa công bố điểm
                'created_by' => $examUser ? $examUser->id : null,
            ]
        );

        // 8. Xếp phòng thi cho ca thi
        $sessionRoom = ExamSessionRoom::firstOrCreate(
            [
                'exam_session_id' => $session->id,
                'exam_room_id' => $roomA101->id,
            ],
            [
                'capacity' => 40,
            ]
        );

        // 9. Phân công cán bộ coi thi (Khoa phân công)
        $facultyUser = User::where('role', User::ROLE_FACULTY)->first();
        InvigilatorAssignment::firstOrCreate(
            [
                'exam_session_id' => $session->id,
                'exam_room_id' => $roomA101->id,
                'user_id' => $invigilator->id,
            ],
            [
                'role_type' => 'invigilator',
                'assigned_by' => $facultyUser ? $facultyUser->id : null,
                'status' => 'assigned',
            ]
        );

        // 10. Gán Sinh viên dự thi (ExamCandidate)
        ExamCandidate::firstOrCreate(
            [
                'exam_session_id' => $session->id,
                'student_id' => $student->id,
            ],
            [
                'exam_room_id' => $roomA101->id,
                'seat_number' => 'S-01',
                'check_in_status' => 'checked_in',
                'check_in_at' => Carbon::now()->subMinutes(10),
            ]
        );

        ExamCandidate::firstOrCreate(
            [
                'exam_session_id' => $session->id,
                'student_id' => $student2->id,
            ],
            [
                'exam_room_id' => $roomA101->id,
                'seat_number' => 'S-02',
                'check_in_status' => 'not_checked_in',
            ]
        );
    }
}
