<?php

namespace Tests\Feature;

use Tests\TestCase;
use App\Models\User;
use App\Models\Subject;
use App\Models\Question;
use Illuminate\Http\UploadedFile;

class QuestionImportJsonTest extends TestCase
{
    protected $teacher;
    protected $subject;

    protected function setUp(): void
    {
        parent::setUp();
        $this->teacher = User::where('role', User::ROLE_TEACHER)->first();
        $this->subject = Subject::first();
    }

    /**
     * Kiểm tra tải file mẫu JSON
     */
    public function test_can_download_sample_json()
    {
        $response = $this->actingAs($this->teacher)->get(route('questions.sample_json'));
        $response->assertStatus(200);
        $response->assertHeader('Content-Disposition', 'attachment; filename="mau_cau_hoi_trac_nghiem.json"');
        
        $data = json_decode($response->getContent(), true);
        $this->assertIsArray($data);
        $this->assertGreaterThan(0, count($data));
        $this->assertArrayHasKey('content', $data[0]);
        $this->assertArrayHasKey('options', $data[0]);
    }

    /**
     * Kiểm tra import hàng loạt câu hỏi bằng việc TẢI TỆP .JSON (UploadedFile)
     */
    public function test_can_import_questions_via_uploaded_json_file()
    {
        $uniqueContent1 = 'Câu hỏi kiểm thử tải file JSON số 1 - ' . uniqid();
        $uniqueContent2 = 'Câu hỏi kiểm thử tải file JSON số 2 - ' . uniqid();

        $sampleQuestions = [
            [
                'content' => $uniqueContent1,
                'difficulty' => 'easy',
                'explanation' => 'Giải thích câu 1',
                'options' => [
                    ['content' => 'Lựa chọn A (Đúng)', 'is_correct' => true],
                    ['content' => 'Lựa chọn B', 'is_correct' => false],
                    ['content' => 'Lựa chọn C', 'is_correct' => false],
                    ['content' => 'Lựa chọn D', 'is_correct' => false],
                ]
            ],
            [
                'content' => $uniqueContent2,
                'difficulty' => 'hard',
                'explanation' => 'Giải thích câu 2',
                'options' => [
                    'Phương án 1 (Đúng)',
                    'Phương án 2 (Sai)',
                    'Phương án 3 (Sai)',
                ],
                'correct_index' => 0
            ]
        ];

        $jsonContent = json_encode($sampleQuestions, JSON_UNESCAPED_UNICODE);
        $uploadedFile = UploadedFile::fake()->createWithContent('cau_hoi_test.json', $jsonContent);

        $response = $this->actingAs($this->teacher)->post(route('questions.import_json'), [
            'subject_id' => $this->subject->id,
            'json_file' => $uploadedFile,
        ]);

        $response->assertRedirect();
        $response->assertSessionHas('success');

        // Kiểm tra trong database
        $q1 = Question::where('content', $uniqueContent1)->first();
        $this->assertNotNull($q1);
        $this->assertEquals('easy', $q1->difficulty);
        $this->assertEquals(4, $q1->options()->count());
        $this->assertTrue((bool)$q1->options()->where('content', 'Lựa chọn A (Đúng)')->first()->is_correct);

        $q2 = Question::where('content', $uniqueContent2)->first();
        $this->assertNotNull($q2);
        $this->assertEquals('hard', $q2->difficulty);
        $this->assertEquals(3, $q2->options()->count());
        $this->assertTrue((bool)$q2->options()->where('content', 'Phương án 1 (Đúng)')->first()->is_correct);
    }

    /**
     * Kiểm tra import hàng loạt câu hỏi bằng việc DÁN TRỰC TIẾP MÃ JSON (json_data)
     */
    public function test_can_import_questions_via_pasted_raw_json()
    {
        $uniqueContentPasted = 'Câu hỏi kiểm thử dán trực tiếp mã JSON - ' . uniqid();

        $rawJson = json_encode([
            [
                'content' => $uniqueContentPasted,
                'difficulty' => 'medium',
                'explanation' => 'Giải thích cho câu dán JSON',
                'options' => [
                    ['content' => 'Đáp án dán 1 (Đúng)', 'is_correct' => true],
                    ['content' => 'Đáp án dán 2', 'is_correct' => false],
                    ['content' => 'Đáp án dán 3', 'is_correct' => false],
                    ['content' => 'Đáp án dán 4', 'is_correct' => false],
                ]
            ]
        ], JSON_UNESCAPED_UNICODE);

        $response = $this->actingAs($this->teacher)->post(route('questions.import_json'), [
            'subject_id' => $this->subject->id,
            'json_data' => $rawJson,
        ]);

        $response->assertRedirect();
        $response->assertSessionHas('success');

        // Kiểm tra trong database đã có câu hỏi dán trực tiếp
        $q = Question::where('content', $uniqueContentPasted)->first();
        $this->assertNotNull($q);
        $this->assertEquals('medium', $q->difficulty);
        $this->assertEquals(4, $q->options()->count());
        $this->assertTrue((bool)$q->options()->where('content', 'Đáp án dán 1 (Đúng)')->first()->is_correct);
    }
}

