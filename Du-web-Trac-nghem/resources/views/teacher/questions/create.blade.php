<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Thêm câu hỏi mới vào Ngân hàng câu hỏi') }}
            </h2>
            <a href="{{ route('questions.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Quay lại danh sách
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-4xl mx-auto sm:px-6 lg:px-8 space-y-6">
            <!-- Banner gợi ý Import hàng loạt bằng file JSON -->
            <div class="bg-gradient-to-r from-indigo-50 to-purple-50 border border-indigo-200 p-5 rounded-2xl flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 shadow-sm">
                <div class="flex items-center space-x-3">
                    <div class="w-10 h-10 rounded-xl bg-indigo-600 text-white flex items-center justify-center text-xl flex-shrink-0">
                        ⚡
                    </div>
                    <div>
                        <h4 class="font-bold text-sm text-indigo-950">Bạn muốn thêm hàng chục câu hỏi cùng lúc?</h4>
                        <p class="text-xs text-indigo-700 mt-0.5">Sử dụng tệp tin <code class="font-mono bg-white px-1.5 py-0.5 rounded border border-indigo-200">.json</code> để tải lên toàn bộ câu hỏi trong 1 giây thay vì nhập từng câu thủ công.</p>
                    </div>
                </div>
                <div class="flex items-center space-x-2">
                    <a href="{{ route('questions.sample_json') }}" class="px-3 py-2 bg-white hover:bg-gray-50 text-indigo-700 text-xs font-bold rounded-xl border border-indigo-200 shadow-sm transition">
                        📥 Tải file mẫu
                    </a>
                    <button type="button" onclick="document.getElementById('importModal').classList.remove('hidden')" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-bold rounded-xl shadow transition">
                        Tải file JSON lên &rarr;
                    </button>
                </div>
            </div>

            <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6 sm:p-8">
                <form action="{{ route('questions.store') }}" method="POST" enctype="multipart/form-data" class="space-y-6">
                    @csrf

                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Môn học <span class="text-red-500">*</span></label>
                            <select name="subject_id" required class="w-full border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm">
                                <option value="">-- Chọn môn học --</option>
                                @foreach($subjects as $subj)
                                    <option value="{{ $subj->id }}" {{ old('subject_id') == $subj->id ? 'selected' : '' }}>
                                        [{{ $subj->code }}] {{ $subj->name }}
                                    </option>
                                @endforeach
                            </select>
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Mức độ khó <span class="text-red-500">*</span></label>
                            <select name="difficulty" required class="w-full border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm">
                                <option value="easy" {{ old('difficulty') == 'easy' ? 'selected' : '' }}>Dễ (Nhận biết)</option>
                                <option value="medium" {{ old('difficulty', 'medium') == 'medium' ? 'selected' : '' }}>Trung bình (Thông hiểu - Vận dụng)</option>
                                <option value="hard" {{ old('difficulty') == 'hard' ? 'selected' : '' }}>Khó (Vận dụng cao)</option>
                            </select>
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Nội dung câu hỏi <span class="text-red-500">*</span></label>
                        <textarea name="content" rows="4" required placeholder="Nhập câu hỏi trắc nghiệm tại đây..." class="w-full border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm">{{ old('content') }}</textarea>
                    </div>

                    <!-- Upload ảnh bản vẽ kiến trúc -->
                    <div class="p-4 bg-purple-50 rounded-lg border border-purple-200">
                        <label class="block text-sm font-bold text-purple-900 mb-1">Hình ảnh / Bản vẽ minh họa (Dành cho đề thi Kiến trúc / Sơ đồ kết cấu)</label>
                        <input type="file" name="image" accept="image/*" class="w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-md file:border-0 file:text-xs file:font-semibold file:bg-purple-600 file:text-white hover:file:bg-purple-700 cursor-pointer">
                        <p class="text-xs text-purple-600 mt-1">Hỗ trợ định dạng PNG, JPG, JPEG, WEBP tối đa 5MB. Không bắt buộc.</p>
                    </div>

                    <!-- Các lựa chọn đáp án -->
                    <div class="space-y-4">
                        <label class="block text-sm font-bold text-gray-700">Các đáp án lựa chọn &bull; <span class="text-indigo-600 font-semibold">Tích chọn đáp án ĐÚNG</span> <span class="text-red-500">*</span></label>

                        @for($i = 0; $i < 4; $i++)
                            @php
                                $letters = ['A', 'B', 'C', 'D'];
                            @endphp
                            <div class="flex items-center space-x-3 p-3 bg-gray-50 rounded-lg border border-gray-200">
                                <div class="flex items-center">
                                    <input type="radio" name="correct_option" value="{{ $i }}" {{ old('correct_option', '0') == $i ? 'checked' : '' }} required class="h-5 w-5 text-indigo-600 focus:ring-indigo-500">
                                </div>
                                <span class="font-bold text-gray-700 w-6">{{ $letters[$i] }}.</span>
                                <input type="text" name="options[{{ $i }}]" value="{{ old('options.' . $i) }}" required placeholder="Nội dung đáp án {{ $letters[$i] }}..." class="flex-grow text-sm border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                            </div>
                        @endfor
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Giải thích đáp án (Tùy chọn)</label>
                        <textarea name="explanation" rows="2" placeholder="Giải thích lý do vì sao đáp án đúng..." class="w-full border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm">{{ old('explanation') }}</textarea>
                    </div>

                    <div class="flex justify-end space-x-3 pt-4 border-t border-gray-100">
                        <a href="{{ route('questions.index') }}" class="px-5 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-semibold rounded-md transition">
                            Hủy bỏ
                        </a>
                        <button type="submit" class="px-6 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Lưu câu hỏi vào ngân hàng
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Modal Import JSON Hàng Loạt Với 2 Lựa Chọn (Sticky Footer Luôn Hiện Nút) -->
    <div id="importModal" class="hidden fixed inset-0 bg-black/60 backdrop-blur-sm z-50 flex items-center justify-center p-3 sm:p-4">
        <div class="bg-white rounded-2xl max-w-2xl w-full max-h-[92vh] flex flex-col shadow-2xl border border-gray-100 overflow-hidden my-auto">
            <!-- HEADER (LUÔN CỐ ĐỊNH Ở TRÊN CÙNG) -->
            <div class="p-5 border-b border-gray-100 flex justify-between items-center bg-white flex-shrink-0">
                <div class="flex items-center space-x-3">
                    <div class="w-10 h-10 rounded-xl bg-indigo-100 text-indigo-600 flex items-center justify-center text-xl">
                        📥
                    </div>
                    <div>
                        <h3 class="font-bold text-lg text-gray-900">Import Ngân Hàng Câu Hỏi JSON</h3>
                        <p class="text-xs text-gray-500">Tải tệp tin .json hoặc dán trực tiếp mã JSON</p>
                    </div>
                </div>
                <button type="button" onclick="document.getElementById('importModal').classList.add('hidden')" class="text-gray-400 hover:text-gray-600 p-1.5 rounded-lg hover:bg-gray-100 transition">
                    <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path></svg>
                </button>
            </div>

            <!-- FORM BAO TOÀN BỘ BODY VÀ FOOTER -->
            <form action="{{ route('questions.import_json') }}" method="POST" enctype="multipart/form-data" class="flex flex-col flex-1 overflow-hidden m-0">
                @csrf
                
                <!-- BODY (CUỘN ĐỘC LẬP KHI DÀI) -->
                <div class="p-5 sm:p-6 overflow-y-auto flex-1 space-y-5">
                    <div>
                        <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Môn học áp dụng <span class="text-red-500">*</span></label>
                        <select name="subject_id" required class="w-full text-sm border-gray-300 rounded-xl shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                            @foreach($subjects as $subj)
                                <option value="{{ $subj->id }}">[{{ $subj->code }}] {{ $subj->name }}</option>
                            @endforeach
                        </select>
                    </div>

                    <!-- 2 LỰA CHỌN TAB -->
                    <div class="border-b border-gray-200">
                        <nav class="flex space-x-4">
                            <button type="button" id="tab_btn_file_create" onclick="switchImportTabCreate('file')" 
                                class="pb-3 px-3 text-sm flex items-center transition border-indigo-600 text-indigo-600 font-bold border-b-2">
                                <span class="mr-1.5 text-base">📁</span> Lựa chọn 1: Tải lên file .json
                            </button>
                            <button type="button" id="tab_btn_paste_create" onclick="switchImportTabCreate('paste')" 
                                class="pb-3 px-3 text-sm flex items-center transition text-gray-500 hover:text-gray-700 font-medium">
                                <span class="mr-1.5 text-base">📋</span> Lựa chọn 2: Dán trực tiếp mã JSON
                            </button>
                        </nav>
                    </div>

                    <!-- KHU VỰC 1: TẢI FILE TỪ MÁY TÍNH -->
                    <div id="tab_content_file_create" class="space-y-4">
                        <div class="p-6 bg-indigo-50/60 rounded-2xl border-2 border-dashed border-indigo-200 text-center hover:border-indigo-400 transition">
                            <div class="flex flex-col items-center">
                                <svg class="w-10 h-10 text-indigo-500 mb-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12"></path>
                                </svg>
                                <label for="json_file_create" class="cursor-pointer">
                                    <span class="text-sm font-bold text-indigo-600 hover:text-indigo-800 bg-white px-4 py-2 rounded-xl border border-indigo-300 shadow-sm inline-block">
                                        📂 Chọn tệp tin .json từ máy tính
                                    </span>
                                    <input id="json_file_create" name="json_file" type="file" accept=".json,.txt,application/json" class="hidden" onchange="document.getElementById('fileNameDisplayCreate').textContent = this.files[0] ? '✓ Đã chọn: ' + this.files[0].name : ''">
                                </label>
                                <p class="text-xs text-gray-500 mt-2">Định dạng hỗ trợ: <code class="font-mono text-indigo-700">.json</code> hoặc <code class="font-mono text-indigo-700">.txt</code> (Tối đa 10MB)</p>
                                <p id="fileNameDisplayCreate" class="mt-2 text-xs font-bold text-emerald-600"></p>
                            </div>
                        </div>

                        <!-- Nút tải file mẫu -->
                        <div class="flex items-center justify-between bg-gray-50 p-3.5 rounded-xl border border-gray-200">
                            <div class="text-xs text-gray-600 flex items-center">
                                <svg class="w-4 h-4 text-gray-500 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
                                Chưa có file mẫu? Tải file mẫu chuẩn:
                            </div>
                            <a href="{{ route('questions.sample_json') }}" class="px-3 py-1.5 bg-white hover:bg-gray-100 text-indigo-600 hover:text-indigo-800 font-bold text-xs rounded-lg border border-gray-200 shadow-sm flex items-center transition">
                                <svg class="w-3.5 h-3.5 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"></path></svg>
                                Tải file mẫu (.json)
                            </a>
                        </div>

                        <!-- Nút Submit Nhanh Trong Tab File -->
                        <button type="submit" class="w-full py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-bold text-sm rounded-xl shadow-md transition flex items-center justify-center space-x-2">
                            <span>🚀</span>
                            <span>Bấm vào đây để Import từ file đã chọn</span>
                        </button>
                    </div>

                    <!-- KHU VỰC 2: DÁN TRỰC TIẾP MÃ JSON -->
                    <div id="tab_content_paste_create" class="hidden space-y-3">
                        <div class="flex justify-between items-center">
                            <label class="block text-xs font-bold text-gray-700 uppercase">Dán chuỗi mã JSON vào ô dưới đây:</label>
                            <div class="flex items-center space-x-2">
                                <button type="button" onclick="pasteSampleJsonCreate('raw_json_textarea_create')" class="text-xs font-bold text-indigo-600 hover:text-indigo-800 bg-indigo-50 px-2.5 py-1 rounded-lg border border-indigo-200 transition">
                                    ✨ Dán mã ví dụ mẫu
                                </button>
                                <button type="button" onclick="document.getElementById('raw_json_textarea_create').value = ''" class="text-xs text-gray-500 hover:text-red-600 px-2 py-1 transition">
                                    🧹 Xóa
                                </button>
                            </div>
                        </div>
                        <textarea id="raw_json_textarea_create" name="json_data" rows="7" placeholder='[
  {
    "content": "Nội dung câu hỏi trắc nghiệm?",
    "difficulty": "medium",
    "explanation": "Giải thích chi tiết (tùy chọn)",
    "options": [
      {"content": "Đáp án A", "is_correct": true},
      {"content": "Đáp án B", "is_correct": false},
      {"content": "Đáp án C", "is_correct": false},
      {"content": "Đáp án D", "is_correct": false}
    ]
  }
]' class="w-full font-mono text-xs border-gray-300 rounded-xl shadow-sm focus:border-indigo-500 focus:ring-indigo-500 bg-gray-50/50 p-3"></textarea>
                        
                        <!-- Nút Submit Nhanh Ngay Dưới Khung Nhập -->
                        <button type="submit" class="w-full py-3 bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-700 hover:to-purple-700 text-white font-bold text-sm rounded-xl shadow-md transition flex items-center justify-center space-x-2">
                            <span>🚀</span>
                            <span>Dán mã xong ➔ Bấm vào đây để Import ngay</span>
                        </button>
                    </div>
                </div>

                <!-- FOOTER (LUÔN CỐ ĐỊNH Ở ĐÁY MODAL, KHÔNG BAO GIỜ BỊ CHE MẤT) -->
                <div class="p-4 bg-gray-50 border-t border-gray-200 flex flex-col sm:flex-row items-center justify-between gap-3 flex-shrink-0">
                    <p class="text-xs text-gray-500 text-center sm:text-left">
                        Hệ thống sẽ tự động tạo các câu hỏi và đáp án vào cơ sở dữ liệu.
                    </p>
                    <div class="flex items-center space-x-3 w-full sm:w-auto">
                        <button type="button" onclick="document.getElementById('importModal').classList.add('hidden')" class="flex-1 sm:flex-initial px-5 py-2.5 bg-white hover:bg-gray-100 text-gray-700 text-sm font-semibold rounded-xl border border-gray-200 transition">
                            Hủy bỏ
                        </button>
                        <button type="submit" class="flex-1 sm:flex-initial px-6 py-2.5 bg-gradient-to-r from-emerald-600 to-emerald-700 hover:from-emerald-700 hover:to-emerald-800 text-white text-sm font-bold rounded-xl shadow-lg transition flex items-center justify-center space-x-1.5">
                            <svg class="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path></svg>
                            <span>TIẾN HÀNH IMPORT</span>
                        </button>
                    </div>
                </div>
            </form>
        </div>
    </div>

    <script>
        function switchImportTabCreate(tab) {
            const fileContent = document.getElementById('tab_content_file_create');
            const pasteContent = document.getElementById('tab_content_paste_create');
            const fileBtn = document.getElementById('tab_btn_file_create');
            const pasteBtn = document.getElementById('tab_btn_paste_create');
            
            if (!fileContent || !pasteContent || !fileBtn || !pasteBtn) return;

            if (tab === 'paste') {
                fileContent.classList.add('hidden');
                pasteContent.classList.remove('hidden');
                
                fileBtn.className = "pb-3 px-3 text-sm flex items-center transition text-gray-500 hover:text-gray-700 font-medium";
                pasteBtn.className = "pb-3 px-3 text-sm flex items-center transition border-indigo-600 text-indigo-600 font-bold border-b-2";
            } else {
                pasteContent.classList.add('hidden');
                fileContent.classList.remove('hidden');
                
                pasteBtn.className = "pb-3 px-3 text-sm flex items-center transition text-gray-500 hover:text-gray-700 font-medium";
                fileBtn.className = "pb-3 px-3 text-sm flex items-center transition border-indigo-600 text-indigo-600 font-bold border-b-2";
            }
        }

        function pasteSampleJsonCreate(textareaId) {
            const sample = `[
  {
    "content": "Trong kiến trúc nhiệt đới, hướng đón gió mát chủ đạo vào mùa hè tại miền Trung Việt Nam là hướng nào?",
    "difficulty": "easy",
    "explanation": "Gió mùa mùa hè thịnh hành tại miền Trung Việt Nam chủ yếu là gió Nam - Đông Nam từ biển.",
    "options": [
      {"content": "Gió Đông Nam và gió Nam", "is_correct": true},
      {"content": "Gió Đông Bắc", "is_correct": false},
      {"content": "Gió Tây Bắc", "is_correct": false},
      {"content": "Gió Bắc", "is_correct": false}
    ]
  },
  {
    "content": "Hệ số truyền nhiệt U (U-value) của kết cấu bao che công trình càng nhỏ thể hiện điều gì?",
    "difficulty": "medium",
    "explanation": "Hệ số U càng nhỏ chứng tỏ khả năng cách nhiệt của kết cấu càng tốt.",
    "options": [
      {"content": "Khả năng cách nhiệt của kết cấu càng tốt", "is_correct": true},
      {"content": "Công trình hấp thụ nhiệt càng nhiều", "is_correct": false},
      {"content": "Độ bền cơ học của vật liệu càng yếu", "is_correct": false},
      {"content": "Chi phí vật liệu càng rẻ", "is_correct": false}
    ]
  }
]`;
            const el = document.getElementById(textareaId);
            if (el) {
                el.value = sample;
            }
        }
    </script>
</x-app-layout>
