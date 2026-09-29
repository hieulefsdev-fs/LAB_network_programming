<x-app-layout>
    <x-slot name="header">
        <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-3">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ __('Ngân hàng Câu hỏi Trắc nghiệm') }}
                </h2>
                <p class="text-xs text-gray-500 mt-0.5">Soạn ngân hàng câu hỏi môn học và chuẩn bị đề thi nộp Phòng Quản lý duyệt</p>
            </div>
            <div class="flex flex-wrap items-center gap-2">
                <button onclick="document.getElementById('importModal').classList.remove('hidden')" class="px-3.5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-bold rounded-lg shadow-sm transition flex items-center">
                    <span class="mr-1.5 text-base">📥</span> Import JSON
                </button>
                <a href="{{ route('questions.create') }}" class="px-3.5 py-2 bg-white hover:bg-gray-50 text-indigo-700 border border-indigo-200 text-xs font-bold rounded-lg shadow-sm transition flex items-center">
                    + Thêm câu hỏi
                </a>
                <a href="{{ route('exams.create') }}" class="px-3.5 py-2 bg-purple-600 hover:bg-purple-700 text-white text-xs font-bold rounded-lg shadow-sm transition flex items-center">
                    + Soạn đề thi mới
                </a>
                <a href="{{ route('exams.index') }}" class="px-3.5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold rounded-lg shadow-sm transition flex items-center">
                    📋 Quản lý & Nộp Đề thi
                </a>
            </div>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- BANNER QUY TRÌNH HƯỚNG DẪN NỘP ĐỀ THI -->
            <div class="bg-gradient-to-r from-blue-50 via-indigo-50 to-purple-50 rounded-2xl p-5 border border-indigo-100 shadow-sm flex flex-col md:flex-row items-center justify-between gap-4">
                <div class="flex items-center space-x-4">
                    <div class="w-12 h-12 rounded-2xl bg-indigo-600 text-white flex items-center justify-center text-2xl flex-shrink-0 shadow-md">
                        🚀
                    </div>
                    <div>
                        <h4 class="font-bold text-gray-900 text-sm md:text-base">Quy trình: 1. Import/Tạo câu hỏi ➔ 2. Soạn đề thi ➔ 3. Nộp duyệt</h4>
                        <p class="text-xs text-gray-600 mt-1">
                            Sau khi import câu hỏi vào ngân hàng, bạn chuyển sang mục 
                            <a href="{{ route('exams.index') }}" class="font-bold text-indigo-700 underline hover:text-indigo-900">Quản lý Đề thi</a> 
                            để soạn đề thi và bấm nút <strong class="text-emerald-700 font-bold bg-emerald-50 px-1.5 py-0.5 rounded border border-emerald-200">"Nộp duyệt"</strong> gửi Phòng Quản lý phê duyệt.
                        </p>
                    </div>
                </div>
                <div class="flex items-center space-x-2 flex-shrink-0 w-full md:w-auto">
                    <a href="{{ route('exams.create') }}" class="flex-1 md:flex-initial text-center px-4 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-bold rounded-xl shadow transition">
                        + Soạn Đề Thi Mới
                    </a>
                    <a href="{{ route('exams.index') }}" class="flex-1 md:flex-initial text-center px-4 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold rounded-xl shadow transition">
                        📋 Danh Sách & Nộp Đề Thi
                    </a>
                </div>
            </div>

            <!-- Bộ lọc & Tìm kiếm -->
            <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm">
                <form action="{{ route('questions.index') }}" method="GET" class="grid grid-cols-1 md:grid-cols-4 gap-4">
                    <div>
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Môn học</label>
                        <select name="subject_id" class="w-full text-sm border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                            <option value="">-- Tất cả môn học --</option>
                            @foreach($subjects as $subj)
                                <option value="{{ $subj->id }}" {{ request('subject_id') == $subj->id ? 'selected' : '' }}>
                                    [{{ $subj->code }}] {{ $subj->name }}
                                </option>
                            @endforeach
                        </select>
                    </div>

                    <div>
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Mức độ</label>
                        <select name="difficulty" class="w-full text-sm border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                            <option value="">-- Tất cả mức độ --</option>
                            <option value="easy" {{ request('difficulty') == 'easy' ? 'selected' : '' }}>Dễ</option>
                            <option value="medium" {{ request('difficulty') == 'medium' ? 'selected' : '' }}>Trung bình</option>
                            <option value="hard" {{ request('difficulty') == 'hard' ? 'selected' : '' }}>Khó</option>
                        </select>
                    </div>

                    <div>
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Từ khóa tìm kiếm</label>
                        <input type="text" name="search" value="{{ request('search') }}" placeholder="Nội dung câu hỏi..." class="w-full text-sm border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                    </div>

                    <div class="flex items-end space-x-2">
                        <button type="submit" class="w-full px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Lọc kết quả
                        </button>
                        <a href="{{ route('questions.index') }}" class="px-3 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-medium rounded-md transition">
                            Đặt lại
                        </a>
                    </div>
                </form>
            </div>

            <!-- Danh sách câu hỏi -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="p-6 divide-y divide-gray-200 space-y-6">
                    @forelse($questions as $index => $q)
                        <div class="pt-6 first:pt-0">
                            <div class="flex justify-between items-start mb-2">
                                <div class="flex items-center space-x-2">
                                    <span class="font-bold text-gray-900">#{{ $q->id }}</span>
                                    <span class="px-2 py-0.5 rounded text-xs font-semibold bg-indigo-50 text-indigo-700 border border-indigo-200">
                                        {{ $q->subject->name ?? 'N/A' }}
                                    </span>
                                    <span class="px-2 py-0.5 rounded text-xs font-semibold 
                                        @if($q->difficulty === 'easy') bg-green-50 text-green-700 border border-green-200
                                        @elseif($q->difficulty === 'hard') bg-red-50 text-red-700 border border-red-200
                                        @else bg-yellow-50 text-yellow-700 border border-yellow-200 @endif">
                                        {{ $q->difficulty_label }}
                                    </span>
                                    @if($q->image)
                                        <span class="px-2 py-0.5 rounded text-xs font-semibold bg-purple-50 text-purple-700 border border-purple-200 flex items-center">
                                            🖼️ Có hình ảnh/bản vẽ
                                        </span>
                                    @endif
                                </div>
                                <div class="flex space-x-2">
                                    <a href="{{ route('questions.edit', $q->id) }}" class="text-xs font-semibold text-blue-600 hover:text-blue-800 bg-blue-50 px-2 py-1 rounded">
                                        Sửa
                                    </a>
                                    <form action="{{ route('questions.destroy', $q->id) }}" method="POST" onsubmit="return confirm('Bạn có chắc chắn muốn xóa câu hỏi này không?');">
                                        @csrf
                                        @method('DELETE')
                                        <button type="submit" class="text-xs font-semibold text-red-600 hover:text-red-800 bg-red-50 px-2 py-1 rounded">
                                            Xóa
                                        </button>
                                    </form>
                                </div>
                            </div>

                            <div class="text-base text-gray-800 font-medium my-2">
                                {{ $q->content }}
                            </div>

                            @if($q->image)
                                <div class="my-3">
                                    <img src="{{ asset('storage/' . $q->image) }}" alt="Hình vẽ minh họa" class="max-h-60 rounded border shadow-sm object-contain bg-gray-50 p-1">
                                </div>
                            @endif

                            <!-- Các đáp án lựa chọn -->
                            <div class="grid grid-cols-1 sm:grid-cols-2 gap-2 mt-3 text-sm">
                                @foreach($q->options as $opt)
                                    <div class="p-2.5 rounded border {{ $opt->is_correct ? 'bg-emerald-50 border-emerald-300 text-emerald-900 font-bold' : 'bg-gray-50 border-gray-200 text-gray-700' }} flex items-center justify-between">
                                        <span>{{ $opt->content }}</span>
                                        @if($opt->is_correct)
                                            <span class="text-xs bg-emerald-600 text-white px-2 py-0.5 rounded font-semibold">Đáp án đúng</span>
                                        @endif
                                    </div>
                                @endforeach
                            </div>

                            @if($q->explanation)
                                <div class="mt-3 p-3 bg-blue-50 border border-blue-100 rounded text-xs text-blue-800">
                                    <strong>Giải thích đáp án:</strong> {{ $q->explanation }}
                                </div>
                            @endif
                        </div>
                    @empty
                        <div class="text-center py-12 text-gray-400">
                            Không tìm thấy câu hỏi nào phù hợp với điều kiện tìm kiếm.
                        </div>
                    @endforelse
                </div>

                @if($questions->hasPages())
                    <div class="p-4 border-t border-gray-200 bg-gray-50">
                        {{ $questions->links() }}
                    </div>
                @endif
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
                                <option value="{{ $subj->id }}" {{ request('subject_id') == $subj->id ? 'selected' : '' }}>
                                    [{{ $subj->code }}] {{ $subj->name }}
                                </option>
                            @endforeach
                        </select>
                    </div>

                    <!-- 2 LỰA CHỌN TAB -->
                    <div class="border-b border-gray-200">
                        <nav class="flex space-x-4">
                            <button type="button" id="tab_btn_file" onclick="switchImportTab('file')" 
                                class="pb-3 px-3 text-sm flex items-center transition border-indigo-600 text-indigo-600 font-bold border-b-2">
                                <span class="mr-1.5 text-base">📁</span> Lựa chọn 1: Tải file .json
                            </button>
                            <button type="button" id="tab_btn_paste" onclick="switchImportTab('paste')" 
                                class="pb-3 px-3 text-sm flex items-center transition text-gray-500 hover:text-gray-700 font-medium">
                                <span class="mr-1.5 text-base">📋</span> Lựa chọn 2: Dán trực tiếp mã JSON
                            </button>
                        </nav>
                    </div>

                    <!-- KHU VỰC 1: TẢI FILE TỪ MÁY TÍNH -->
                    <div id="tab_content_file" class="space-y-4">
                        <div class="p-6 bg-indigo-50/60 rounded-2xl border-2 border-dashed border-indigo-200 text-center hover:border-indigo-400 transition">
                            <div class="flex flex-col items-center">
                                <svg class="w-10 h-10 text-indigo-500 mb-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12"></path>
                                </svg>
                                <label for="json_file" class="cursor-pointer">
                                    <span class="text-sm font-bold text-indigo-600 hover:text-indigo-800 bg-white px-4 py-2 rounded-xl border border-indigo-300 shadow-sm inline-block">
                                        📂 Chọn tệp tin .json từ máy tính
                                    </span>
                                    <input id="json_file" name="json_file" type="file" accept=".json,.txt,application/json" class="hidden" onchange="document.getElementById('fileNameDisplay').textContent = this.files[0] ? '✓ Đã chọn: ' + this.files[0].name : ''">
                                </label>
                                <p class="text-xs text-gray-500 mt-2">Định dạng hỗ trợ: <code class="font-mono text-indigo-700">.json</code> hoặc <code class="font-mono text-indigo-700">.txt</code> (Tối đa 10MB)</p>
                                <p id="fileNameDisplay" class="mt-2 text-xs font-bold text-emerald-600"></p>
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
                    <div id="tab_content_paste" class="hidden space-y-3">
                        <div class="flex justify-between items-center">
                            <label class="block text-xs font-bold text-gray-700 uppercase">Dán chuỗi mã JSON vào ô dưới đây:</label>
                            <div class="flex items-center space-x-2">
                                <button type="button" onclick="pasteSampleJson('raw_json_textarea')" class="text-xs font-bold text-indigo-600 hover:text-indigo-800 bg-indigo-50 px-2.5 py-1 rounded-lg border border-indigo-200 transition">
                                    ✨ Dán mã ví dụ mẫu
                                </button>
                                <button type="button" onclick="document.getElementById('raw_json_textarea').value = ''" class="text-xs text-gray-500 hover:text-red-600 px-2 py-1 transition">
                                    🧹 Xóa
                                </button>
                            </div>
                        </div>
                        <textarea id="raw_json_textarea" name="json_data" rows="7" placeholder='[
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
        function switchImportTab(tab) {
            const fileContent = document.getElementById('tab_content_file');
            const pasteContent = document.getElementById('tab_content_paste');
            const fileBtn = document.getElementById('tab_btn_file');
            const pasteBtn = document.getElementById('tab_btn_paste');
            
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

        function pasteSampleJson(textareaId) {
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
