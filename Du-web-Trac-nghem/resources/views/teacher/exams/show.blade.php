<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ $exam->title }}
                </h2>
                <div class="text-xs text-gray-500 font-mono mt-0.5">
                    Mã đề: {{ $exam->code }} &bull; Môn: {{ $exam->subject->name ?? 'N/A' }} &bull; Thời lượng: {{ $exam->duration_minutes }} phút
                </div>
            </div>
            <div class="flex items-center space-x-3">
                <a href="{{ route('exams.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                    &larr; Danh sách đề
                </a>

                @if($exam->status === 'DRAFT')
                    <a href="{{ route('exams.build', $exam->id) }}" class="px-4 py-2 bg-indigo-50 text-indigo-700 hover:bg-indigo-100 text-xs font-semibold rounded-md border border-indigo-200 transition">
                        Thay đổi câu hỏi
                    </a>
                    <form action="{{ route('exams.submit_review', $exam->id) }}" method="POST" onsubmit="return confirm('Bạn có chắc chắn muốn nộp đề thi này cho Phòng Quản lý kiểm duyệt?');">
                        @csrf
                        <button type="submit" class="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded-md shadow transition">
                            📤 Nộp duyệt cho Phòng Quản lý
                        </button>
                    </form>
                @elseif($exam->status === 'NEED_REVISION')
                    <a href="{{ route('exams.revise', $exam->id) }}" class="px-4 py-2 bg-amber-600 hover:bg-amber-700 text-white text-xs font-bold rounded-md shadow transition">
                        ⚠️ Xem phản hồi & Sửa đề
                    </a>
                @endif
            </div>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Banner trạng thái -->
            <div class="p-4 rounded-xl border flex items-center justify-between
                @if($exam->status === 'APPROVED') bg-green-50 border-green-200 text-green-900
                @elseif($exam->status === 'NEED_REVISION') bg-amber-50 border-amber-300 text-amber-900
                @elseif($exam->status === 'SUBMITTED' || $exam->status === 'REVIEWING') bg-blue-50 border-blue-200 text-blue-900
                @else bg-gray-50 border-gray-200 text-gray-800 @endif">
                <div class="flex items-center space-x-3">
                    <span class="text-2xl">
                        @if($exam->status === 'APPROVED') ✅
                        @elseif($exam->status === 'NEED_REVISION') ⚠️
                        @elseif($exam->status === 'SUBMITTED' || $exam->status === 'REVIEWING') ⏳
                        @else 📝 @endif
                    </span>
                    <div>
                        <div class="font-bold text-sm">Trạng thái: {{ $exam->status_label }}</div>
                        <div class="text-xs opacity-80">
                            @if($exam->status === 'APPROVED')
                                Đề thi đã được duyệt chính thức bởi Phòng Quản lý và sẵn sàng để Phòng Khảo thí sử dụng cho ca thi.
                            @elseif($exam->status === 'NEED_REVISION')
                                <strong>Lý do yêu cầu sửa:</strong> "{{ $exam->review_feedback }}"
                            @elseif($exam->status === 'SUBMITTED' || $exam->status === 'REVIEWING')
                                Đề thi đang trong hàng đợi kiểm duyệt của Phòng Quản lý.
                            @else
                                Đề thi đang ở dạng bản nháp. Vui lòng hoàn thành câu hỏi và nhấn "Nộp duyệt".
                            @endif
                        </div>
                    </div>
                </div>
                <div class="text-right">
                    <span class="text-xs font-bold uppercase tracking-wider block opacity-70">Tổng số câu</span>
                    <span class="text-2xl font-black">{{ $exam->questions->count() }} câu</span>
                </div>
            </div>

            <!-- Danh sách câu hỏi trong đề thi -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center">
                    <h3 class="font-bold text-base text-gray-800">Cấu trúc chi tiết các câu hỏi trong đề</h3>
                    <span class="text-xs text-gray-500">Mỗi câu chiếm {{ $exam->questions->count() > 0 ? round($exam->total_points / $exam->questions->count(), 2) : 0 }} điểm</span>
                </div>

                <div class="p-6 divide-y divide-gray-200 space-y-6">
                    @forelse($exam->questions as $idx => $q)
                        <div class="pt-6 first:pt-0">
                            <div class="flex items-center justify-between mb-2">
                                <span class="font-bold text-indigo-700 text-sm">Câu {{ $idx + 1 }}:</span>
                                <span class="text-xs font-semibold px-2 py-0.5 rounded 
                                    @if($q->difficulty === 'easy') bg-green-50 text-green-700 border border-green-200
                                    @elseif($q->difficulty === 'hard') bg-red-50 text-red-700 border border-red-200
                                    @else bg-yellow-50 text-yellow-700 border border-yellow-200 @endif">
                                    {{ $q->difficulty_label }}
                                </span>
                            </div>

                            <p class="text-gray-900 font-medium mb-3">{{ $q->content }}</p>

                            @if($q->image)
                                <div class="my-3">
                                    <img src="{{ asset('storage/' . $q->image) }}" alt="Bản vẽ câu hỏi" class="max-h-56 rounded border p-1 bg-gray-50 object-contain">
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
                                <div class="mt-2 text-xs text-gray-500 italic bg-gray-50 p-2 rounded">
                                    <strong>Giải thích:</strong> {{ $q->explanation }}
                                </div>
                            @endif
                        </div>
                    @empty
                        <div class="text-center py-12 text-gray-400">
                            Đề thi này chưa có câu hỏi nào.
                            <a href="{{ route('exams.build', $exam->id) }}" class="text-indigo-600 underline font-semibold ml-1">Chọn câu hỏi ngay</a>
                        </div>
                    @endforelse
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
