<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ __('Thẩm định & Phê duyệt Đề thi') }}
                </h2>
                <div class="text-xs text-gray-500 font-mono mt-0.5">
                    Đề: {{ $exam->title }} &bull; Giảng viên: {{ $exam->creator->name ?? 'N/A' }} &bull; Môn: {{ $exam->subject->name ?? 'N/A' }}
                </div>
            </div>
            <div class="flex items-center space-x-3">
                <a href="{{ route('manager.exams.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                    &larr; Danh sách đề
                </a>

                @if($exam->status !== 'APPROVED')
                    <button type="button" onclick="document.getElementById('revisionModal').classList.remove('hidden')" class="px-4 py-2 bg-amber-600 hover:bg-amber-700 text-white text-xs font-bold rounded-md shadow transition">
                        ⚠️ Yêu cầu giảng viên sửa
                    </button>

                    <form action="{{ route('manager.exams.approve', $exam->id) }}" method="POST" onsubmit="return confirm('Bạn có chắc chắn muốn PHÊ DUYỆT đề thi này? Đề thi sẽ được chuyển sang Kho đề chính thức để Phòng Khảo thí sử dụng.');">
                        @csrf
                        <button type="submit" class="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold rounded-md shadow-md transition">
                            ✅ PHÊ DUYỆT ĐỀ THI
                        </button>
                    </form>
                @else
                    <button type="button" onclick="document.getElementById('shuffleModal').classList.remove('hidden')" class="px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white text-xs font-bold rounded-md shadow transition">
                        🔀 Trộn đề / Tạo mã đề hoán vị
                    </button>
                @endif
            </div>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Thống kê Ma trận đề thi -->
            <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm text-center">
                    <span class="text-xs font-bold text-gray-400 uppercase">Tổng số câu hỏi</span>
                    <span class="text-2xl font-black text-indigo-700 block mt-1">{{ $exam->questions->count() }} câu</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm text-center">
                    <span class="text-xs font-bold text-green-600 uppercase">Câu Dễ (Nhận biết)</span>
                    <span class="text-2xl font-black text-green-700 block mt-1">{{ $difficultyMatrix['easy'] }} câu</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm text-center">
                    <span class="text-xs font-bold text-yellow-600 uppercase">Câu Trung bình (Thông hiểu)</span>
                    <span class="text-2xl font-black text-yellow-700 block mt-1">{{ $difficultyMatrix['medium'] }} câu</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm text-center">
                    <span class="text-xs font-bold text-red-600 uppercase">Câu Khó (Vận dụng)</span>
                    <span class="text-2xl font-black text-red-700 block mt-1">{{ $difficultyMatrix['hard'] }} câu</span>
                </div>
            </div>

            <!-- Chi tiết nội dung các câu hỏi -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800">Kiểm tra chi tiết từng câu hỏi & đáp án đúng</h3>
                    <span class="text-xs text-gray-500 font-mono">Phiên bản đề: v{{ $exam->version }}</span>
                </div>

                <div class="p-6 divide-y divide-gray-200 space-y-6">
                    @forelse($exam->questions as $idx => $q)
                        <div class="pt-6 first:pt-0">
                            <div class="flex items-center justify-between mb-2">
                                <div class="flex items-center space-x-2">
                                    <span class="font-bold text-gray-900 text-sm">Câu {{ $idx + 1 }}:</span>
                                    <span class="text-xs font-semibold px-2 py-0.5 rounded
                                        @if($q->difficulty === 'easy') bg-green-50 text-green-700 border border-green-200
                                        @elseif($q->difficulty === 'hard') bg-red-50 text-red-700 border border-red-200
                                        @else bg-yellow-50 text-yellow-700 border border-yellow-200 @endif">
                                        {{ $q->difficulty_label }}
                                    </span>
                                    @if($q->image)
                                        <span class="text-xs font-semibold px-2 py-0.5 rounded bg-purple-50 text-purple-700 border border-purple-200">
                                            🖼️ Có bản vẽ
                                        </span>
                                    @endif
                                </div>
                            </div>

                            <p class="text-gray-900 font-medium mb-3">{{ $q->content }}</p>

                            @if($q->image)
                                <div class="my-3">
                                    <img src="{{ asset('storage/' . $q->image) }}" alt="Bản vẽ" class="max-h-60 rounded border p-1 bg-white object-contain shadow-sm">
                                </div>
                            @endif

                            <div class="grid grid-cols-1 sm:grid-cols-2 gap-2 text-sm mt-3">
                                @foreach($q->options as $opt)
                                    <div class="p-2.5 rounded border {{ $opt->is_correct ? 'bg-emerald-50 border-emerald-300 text-emerald-900 font-bold' : 'bg-gray-50 border-gray-200 text-gray-700' }} flex items-center justify-between">
                                        <span>{{ $opt->content }}</span>
                                        @if($opt->is_correct)
                                            <span class="text-xs bg-emerald-600 text-white px-2 py-0.5 rounded font-bold">Đáp án đúng</span>
                                        @endif
                                    </div>
                                @endforeach
                            </div>

                            @if($q->explanation)
                                <div class="mt-2 text-xs text-gray-500 italic bg-blue-50 p-2 rounded border border-blue-100">
                                    <strong>Giải thích:</strong> {{ $q->explanation }}
                                </div>
                            @endif
                        </div>
                    @empty
                        <div class="text-center py-12 text-gray-400">Đề thi không có câu hỏi nào.</div>
                    @endforelse
                </div>
            </div>

        </div>
    </div>

    <!-- Modal Yêu cầu chỉnh sửa -->
    <div id="revisionModal" class="hidden fixed inset-0 bg-black bg-opacity-50 z-50 flex items-center justify-center p-4">
        <div class="bg-white rounded-xl max-w-lg w-full p-6 shadow-xl">
            <h3 class="font-bold text-lg text-gray-800 mb-2">Trả đề về yêu cầu Giảng viên chỉnh sửa</h3>
            <p class="text-xs text-gray-500 mb-4">Vui lòng nêu rõ lý do, lỗi nội dung hoặc ma trận câu hỏi cần điều chỉnh.</p>
            <form action="{{ route('manager.exams.request_revision', $exam->id) }}" method="POST">
                @csrf
                <div class="mb-4">
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Nội dung phản hồi / Yêu cầu <span class="text-red-500">*</span></label>
                    <textarea name="review_feedback" rows="5" required placeholder="Ví dụ: Cần tăng thêm 2 câu khó thuộc chương 3; câu số 5 bị trùng đáp án..." class="w-full text-sm border-gray-300 rounded-md"></textarea>
                </div>
                <div class="flex justify-end space-x-2">
                    <button type="button" onclick="document.getElementById('revisionModal').classList.add('hidden')" class="px-4 py-2 bg-gray-200 text-gray-700 text-sm font-semibold rounded-md">Hủy</button>
                    <button type="submit" class="px-5 py-2 bg-amber-600 hover:bg-amber-700 text-white text-sm font-bold rounded-md">Gửi yêu cầu chỉnh sửa</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Modal Trộn đề -->
    <div id="shuffleModal" class="hidden fixed inset-0 bg-black bg-opacity-50 z-50 flex items-center justify-center p-4">
        <div class="bg-white rounded-xl max-w-md w-full p-6 shadow-xl">
            <h3 class="font-bold text-lg text-gray-800 mb-2">Trộn đề thi & Tạo mã đề hoán vị</h3>
            <p class="text-xs text-gray-500 mb-4">Hệ thống sẽ đảo ngẫu nhiên thứ tự câu hỏi và tạo ra một đề thi mới với mã đề bạn chỉ định.</p>
            <form action="{{ route('manager.exams.shuffle', $exam->id) }}" method="POST">
                @csrf
                <div class="mb-4">
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Mã đề hoán vị mới <span class="text-red-500">*</span></label>
                    <input type="text" name="variant_code" required value="{{ $exam->code }}-B" class="w-full text-sm border-gray-300 rounded-md">
                </div>
                <div class="flex justify-end space-x-2">
                    <button type="button" onclick="document.getElementById('shuffleModal').classList.add('hidden')" class="px-4 py-2 bg-gray-200 text-gray-700 text-sm font-semibold rounded-md">Hủy</button>
                    <button type="submit" class="px-5 py-2 bg-purple-600 hover:bg-purple-700 text-white text-sm font-bold rounded-md">Tạo mã đề hoán vị</button>
                </div>
            </form>
        </div>
    </div>
</x-app-layout>
