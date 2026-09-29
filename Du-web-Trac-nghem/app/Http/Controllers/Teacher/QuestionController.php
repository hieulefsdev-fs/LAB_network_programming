<?php

namespace App\Http\Controllers\Teacher;

use App\Http\Controllers\Controller;
use App\Models\Question;
use App\Models\QuestionOption;
use App\Models\Subject;
use App\Services\ActivityLogger;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;

class QuestionController extends Controller
{
    public function index(Request $request)
    {
        $query = Question::with(['subject', 'options', 'creator'])->latest();

        // Lọc theo môn học
        if ($request->filled('subject_id')) {
            $query->where('subject_id', $request->subject_id);
        }

        // Lọc theo độ khó
        if ($request->filled('difficulty')) {
            $query->where('difficulty', $request->difficulty);
        }

        // Tìm kiếm nội dung
        if ($request->filled('search')) {
            $query->where('content', 'like', '%' . $request->search . '%');
        }

        $questions = $query->paginate(15)->withQueryString();
        $subjects = Subject::all();

        return view('teacher.questions.index', compact('questions', 'subjects'));
    }

    public function create()
    {
        $subjects = Subject::all();
        return view('teacher.questions.create', compact('subjects'));
    }

    public function store(Request $request)
    {
        $request->validate([
            'subject_id' => 'required|exists:subjects,id',
            'content' => 'required|string',
            'difficulty' => 'required|in:easy,medium,hard',
            'image' => 'nullable|image|mimes:jpeg,png,jpg,gif,webp|max:5120', // Hỗ trợ bản vẽ kiến trúc đến 5MB
            'explanation' => 'nullable|string',
            'options' => 'required|array|min:2',
            'options.*' => 'required|string',
            'correct_option' => 'required|integer|min:0',
        ]);

        DB::beginTransaction();
        try {
            $imagePath = null;
            if ($request->hasFile('image')) {
                $imagePath = $request->file('image')->store('questions', 'public');
            }

            $question = Question::create([
                'subject_id' => $request->subject_id,
                'content' => $request->content,
                'image' => $imagePath,
                'explanation' => $request->explanation,
                'type' => 'single_choice',
                'difficulty' => $request->difficulty,
                'status' => 'active',
                'created_by' => auth()->id(),
            ]);

            foreach ($request->options as $index => $optionContent) {
                QuestionOption::create([
                    'question_id' => $question->id,
                    'content' => $optionContent,
                    'is_correct' => ($index == $request->correct_option),
                ]);
            }

            ActivityLogger::log('create_question', $question, 'Tạo câu hỏi mới: ' . substr($question->content, 0, 50));
            DB::commit();

            return redirect()->route('questions.index')->with('success', 'Đã thêm câu hỏi trắc nghiệm mới thành công!');
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->withInput()->with('error', 'Lỗi khi lưu câu hỏi: ' . $e->getMessage());
        }
    }

    public function edit(Question $question)
    {
        $question->load('options');
        $subjects = Subject::all();
        return view('teacher.questions.edit', compact('question', 'subjects'));
    }

    public function update(Request $request, Question $question)
    {
        $request->validate([
            'subject_id' => 'required|exists:subjects,id',
            'content' => 'required|string',
            'difficulty' => 'required|in:easy,medium,hard',
            'image' => 'nullable|image|mimes:jpeg,png,jpg,gif,webp|max:5120',
            'explanation' => 'nullable|string',
            'options' => 'required|array|min:2',
            'options.*' => 'required|string',
            'correct_option' => 'required|integer|min:0',
        ]);

        DB::beginTransaction();
        try {
            $imagePath = $question->image;
            if ($request->hasFile('image')) {
                if ($question->image && Storage::disk('public')->exists($question->image)) {
                    Storage::disk('public')->delete($question->image);
                }
                $imagePath = $request->file('image')->store('questions', 'public');
            } elseif ($request->boolean('remove_image')) {
                if ($question->image && Storage::disk('public')->exists($question->image)) {
                    Storage::disk('public')->delete($question->image);
                }
                $imagePath = null;
            }

            $question->update([
                'subject_id' => $request->subject_id,
                'content' => $request->content,
                'image' => $imagePath,
                'explanation' => $request->explanation,
                'difficulty' => $request->difficulty,
            ]);

            // Cập nhật các đáp án
            $question->options()->delete();
            foreach ($request->options as $index => $optionContent) {
                QuestionOption::create([
                    'question_id' => $question->id,
                    'content' => $optionContent,
                    'is_correct' => ($index == $request->correct_option),
                ]);
            }

            ActivityLogger::log('update_question', $question, 'Cập nhật câu hỏi #' . $question->id);
            DB::commit();

            return redirect()->route('questions.index')->with('success', 'Đã cập nhật câu hỏi thành công!');
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->withInput()->with('error', 'Lỗi khi cập nhật câu hỏi: ' . $e->getMessage());
        }
    }

    public function destroy(Question $question)
    {
        // Kiểm tra xem câu hỏi đã được gắn vào đề thi nào chưa
        $usedInExams = DB::table('exam_questions')->where('question_id', $question->id)->count();
        if ($usedInExams > 0) {
            return back()->with('error', 'Câu hỏi này đang được sử dụng trong ' . $usedInExams . ' đề thi, không thể xóa!');
        }

        DB::beginTransaction();
        try {
            if ($question->image && Storage::disk('public')->exists($question->image)) {
                Storage::disk('public')->delete($question->image);
            }
            $question->options()->delete();
            $question->delete();

            ActivityLogger::log('delete_question', $question, 'Xóa câu hỏi #' . $question->id);
            DB::commit();

            return redirect()->route('questions.index')->with('success', 'Đã xóa câu hỏi khỏi ngân hàng câu hỏi!');
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->with('error', 'Lỗi khi xóa câu hỏi: ' . $e->getMessage());
        }
    }

    /**
     * Tải file JSON mẫu chuẩn để giảng viên soạn câu hỏi
     */
    public function sampleJson()
    {
        $sampleData = [
            [
                'content' => 'Trong đồ án kiến trúc nhiệt đới, hướng đón gió mát chủ đạo vào mùa hè tại miền Trung Việt Nam là hướng nào?',
                'difficulty' => 'easy',
                'explanation' => 'Gió mùa mùa hè thịnh hành tại miền Trung Việt Nam chủ yếu là gió Nam - Đông Nam từ biển.',
                'options' => [
                    ['content' => 'Gió Đông Nam và gió Nam', 'is_correct' => true],
                    ['content' => 'Gió Đông Bắc', 'is_correct' => false],
                    ['content' => 'Gió Tây Bắc', 'is_correct' => false],
                    ['content' => 'Gió Bắc', 'is_correct' => false],
                ]
            ],
            [
                'content' => 'Hệ số truyền nhiệt U (U-value) của kết cấu bao che công trình càng nhỏ thể hiện điều gì?',
                'difficulty' => 'medium',
                'explanation' => 'Hệ số U càng nhỏ chứng tỏ khả năng cách nhiệt của kết cấu tường/kính càng tốt, giảm tải truyền nhiệt qua vỏ bao che.',
                'options' => [
                    ['content' => 'Khả năng cách nhiệt của kết cấu càng tốt', 'is_correct' => true],
                    ['content' => 'Công trình hấp thụ nhiệt càng nhiều', 'is_correct' => false],
                    ['content' => 'Độ bền cơ học của vật liệu càng yếu', 'is_correct' => false],
                    ['content' => 'Chi phí vật liệu càng rẻ', 'is_correct' => false],
                ]
            ],
            [
                'content' => 'Thức cột nào sau đây trong kiến trúc Hy Lạp cổ đại có đầu cột trang trí họa tiết lá cây Acanthus (lá gai)?',
                'difficulty' => 'hard',
                'explanation' => 'Thức cột Corinthian đặc trưng với hoa văn trang trí đầu cột bằng 2 tầng lá Acanthus uốn lượn tinh xảo.',
                'options' => [
                    ['content' => 'Thức cột Corinthian', 'is_correct' => true],
                    ['content' => 'Thức cột Doric', 'is_correct' => false],
                    ['content' => 'Thức cột Ionic', 'is_correct' => false],
                    ['content' => 'Thức cột Tuscan', 'is_correct' => false],
                ]
            ],
        ];

        return response()->json($sampleData, 200, [
            'Content-Disposition' => 'attachment; filename="mau_cau_hoi_trac_nghiem.json"',
            'Content-Type' => 'application/json; charset=utf-8'
        ], JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
    }

    /**
     * Import hàng loạt câu hỏi bằng file JSON hoặc dán text JSON
     */
    public function importJson(Request $request)
    {
        $request->validate([
            'subject_id' => 'required|exists:subjects,id',
            'json_file' => 'nullable|file|max:10240', // File tối đa 10MB
            'json_data' => 'nullable|string',
        ]);

        $jsonString = null;

        // Ưu tiên đọc từ file upload (.json hoặc .txt)
        if ($request->hasFile('json_file')) {
            $file = $request->file('json_file');
            $extension = strtolower($file->getClientOriginalExtension());
            if (!in_array($extension, ['json', 'txt'])) {
                return back()->with('error', 'Vui lòng chọn tệp tin có định dạng .json hoặc .txt!');
            }
            $jsonString = file_get_contents($file->getRealPath());
        } elseif ($request->filled('json_data')) {
            $jsonString = $request->json_data;
        } else {
            return back()->with('error', 'Vui lòng tải lên tệp tin .json hoặc dán nội dung JSON vào ô nhập liệu!');
        }

        // Loại bỏ BOM nếu có
        $jsonString = preg_replace('/^\xEF\xBB\xBF/', '', trim($jsonString));

        $data = json_decode($jsonString, true);
        if (json_last_error() !== JSON_ERROR_NONE || !is_array($data)) {
            return back()->with('error', 'Tệp tin JSON bị lỗi định dạng: ' . json_last_error_msg());
        }

        if (empty($data)) {
            return back()->with('error', 'Tệp JSON không chứa dữ liệu câu hỏi nào!');
        }

        $count = 0;
        DB::beginTransaction();
        try {
            foreach ($data as $itemIndex => $item) {
                if (empty($item['content'])) {
                    continue;
                }

                $difficulty = in_array($item['difficulty'] ?? '', ['easy', 'medium', 'hard']) ? $item['difficulty'] : 'medium';

                $q = Question::create([
                    'subject_id' => $request->subject_id,
                    'content' => trim($item['content']),
                    'explanation' => isset($item['explanation']) ? trim($item['explanation']) : null,
                    'type' => 'single_choice',
                    'difficulty' => $difficulty,
                    'status' => 'active',
                    'created_by' => auth()->id(),
                ]);

                // Xử lý các đáp án (Hỗ trợ nhiều dạng format linh hoạt)
                $hasCorrect = false;

                if (isset($item['options']) && is_array($item['options'])) {
                    // Dạng 1: options là mảng đối tượng: [{"content": "...", "is_correct": true}, ...]
                    if (isset($item['options'][0]) && is_array($item['options'][0])) {
                        foreach ($item['options'] as $opt) {
                            $isCorrect = (bool)($opt['is_correct'] ?? false);
                            if ($isCorrect) $hasCorrect = true;

                            QuestionOption::create([
                                'question_id' => $q->id,
                                'content' => trim($opt['content'] ?? ''),
                                'is_correct' => $isCorrect,
                            ]);
                        }
                    } 
                    // Dạng 2: options là mảng chuỗi đơn: ["A", "B", "C", "D"] kèm correct_index hoặc correct_option
                    elseif (isset($item['options'][0]) && is_string($item['options'][0])) {
                        $correctIndex = $item['correct_index'] ?? ($item['correct_option'] ?? 0);
                        foreach ($item['options'] as $idx => $optContent) {
                            $isCorrect = ($idx == $correctIndex);
                            if ($isCorrect) $hasCorrect = true;

                            QuestionOption::create([
                                'question_id' => $q->id,
                                'content' => trim($optContent),
                                'is_correct' => $isCorrect,
                            ]);
                        }
                    }
                    // Dạng 3: options là object key-value: {"A": "Nội dung", "B": "Nội dung"} kèm correct_answer: "A"
                    else {
                        $correctKey = $item['correct_answer'] ?? ($item['correct_option'] ?? null);
                        foreach ($item['options'] as $key => $optContent) {
                            $isCorrect = (strtoupper((string)$key) === strtoupper((string)$correctKey));
                            if ($isCorrect) $hasCorrect = true;

                            QuestionOption::create([
                                'question_id' => $q->id,
                                'content' => trim((string)$optContent),
                                'is_correct' => $isCorrect,
                            ]);
                        }
                    }
                }

                // Nếu chưa có đáp án đúng được đánh dấu, mặc định lấy đáp án đầu tiên
                if (!$hasCorrect) {
                    $firstOption = $q->options()->first();
                    if ($firstOption) {
                        $firstOption->update(['is_correct' => true]);
                    }
                }

                $count++;
            }

            ActivityLogger::log('import_questions_json', null, "Import thành công $count câu hỏi từ file JSON vào môn học #" . $request->subject_id);
            DB::commit();

            return redirect()->route('questions.index', ['subject_id' => $request->subject_id])
                ->with('success', "Đã import thành công $count câu hỏi vào ngân hàng môn học! Bạn có thể bấm '+ Soạn đề thi mới' hoặc vào 'Quản lý & Nộp Đề thi' để nộp cho Phòng Quản lý duyệt.");
        } catch (\Throwable $e) {
            DB::rollBack();
            return back()->with('error', 'Lỗi trong quá trình import dữ liệu: ' . $e->getMessage());
        }
    }
}
