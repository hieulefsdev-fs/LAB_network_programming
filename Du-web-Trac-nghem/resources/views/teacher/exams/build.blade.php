<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ __('Chọn câu hỏi cho đề: ' . $exam->title) }}
                </h2>
                <div class="text-xs text-gray-500 font-mono mt-0.5">
                    Môn: {{ $exam->subject->name ?? 'N/A' }} &bull; Đã chọn: <span id="selectedCount" class="font-bold text-indigo-600">{{ count($selectedQuestions) }}</span> câu hỏi
                </div>
            </div>
            <a href="{{ route('exams.show', $exam->id) }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Xem trước đề
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8">
            <form action="{{ route('exams.store_questions', $exam->id) }}" method="POST">
                @csrf

                <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden mb-6">
                    <div class="p-4 bg-gray-50 border-b border-gray-200 flex justify-between items-center">
                        <div class="text-sm font-bold text-gray-700">
                            Danh sách câu hỏi ngân hàng của môn [{{ $exam->subject->name ?? '' }}]
                        </div>
                        <div class="space-x-2">
                            <button type="button" onclick="toggleSelectAll(true)" class="text-xs text-indigo-600 hover:underline font-semibold">Chọn tất cả</button>
                            <span class="text-gray-300">|</span>
                            <button type="button" onclick="toggleSelectAll(false)" class="text-xs text-red-600 hover:underline font-semibold">Bỏ chọn tất cả</button>
                        </div>
                    </div>

                    <div class="p-6 divide-y divide-gray-200 space-y-4">
                        @forelse($questions as $q)
                            @php
                                $isSelected = in_array($q->id, $selectedQuestions);
                            @endphp
                            <div class="pt-4 first:pt-0 flex items-start space-x-4">
                                <div class="pt-1">
                                    <input type="checkbox" name="questions[]" value="{{ $q->id }}" 
                                        {{ $isSelected ? 'checked' : '' }}
                                        class="question-checkbox h-5 w-5 text-indigo-600 rounded border-gray-300 focus:ring-indigo-500 cursor-pointer"
                                        onchange="updateCounter()">
                                </div>
                                <div class="flex-grow">
                                    <div class="flex items-center space-x-2 mb-1">
                                        <span class="font-bold text-gray-800 text-sm">#{{ $q->id }}</span>
                                        <span class="text-xs px-2 py-0.5 rounded font-semibold
                                            @if($q->difficulty === 'easy') bg-green-50 text-green-700 border border-green-200
                                            @elseif($q->difficulty === 'hard') bg-red-50 text-red-700 border border-red-200
                                            @else bg-yellow-50 text-yellow-700 border border-yellow-200 @endif">
                                            {{ $q->difficulty_label }}
                                        </span>
                                        @if($q->image)
                                            <span class="text-xs px-2 py-0.5 rounded bg-purple-50 text-purple-700 border border-purple-200 font-semibold">
                                                🖼️ Có ảnh bản vẽ
                                            </span>
                                        @endif
                                    </div>
                                    <p class="text-gray-900 text-sm font-medium">{{ $q->content }}</p>
                                    @if($q->image)
                                        <div class="my-2">
                                            <img src="{{ asset('storage/' . $q->image) }}" alt="Bản vẽ" class="max-h-36 rounded border p-1 bg-white">
                                        </div>
                                    @endif
                                    <div class="text-xs text-gray-500 mt-1">
                                        {{ $q->options->count() }} đáp án lựa chọn
                                    </div>
                                </div>
                            </div>
                        @empty
                            <div class="text-center py-12 text-gray-400">
                                Chưa có câu hỏi nào trong ngân hàng cho môn này.
                                <a href="{{ route('questions.create') }}" class="text-indigo-600 underline font-semibold ml-1">Thêm câu hỏi mới</a>
                            </div>
                        @endforelse
                    </div>

                    <div class="p-4 bg-gray-50 border-t border-gray-200 flex justify-between items-center">
                        <span class="text-sm text-gray-600">
                            Đã chọn: <strong id="bottomSelectedCount" class="text-indigo-600">{{ count($selectedQuestions) }}</strong> câu hỏi
                        </span>
                        <button type="submit" class="px-6 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold text-sm rounded-md shadow transition">
                            Lưu cấu hình câu hỏi cho đề thi
                        </button>
                    </div>
                </div>
            </form>
        </div>
    </div>

    <script>
        function updateCounter() {
            const count = document.querySelectorAll('.question-checkbox:checked').length;
            document.getElementById('selectedCount').innerText = count;
            document.getElementById('bottomSelectedCount').innerText = count;
        }

        function toggleSelectAll(checked) {
            document.querySelectorAll('.question-checkbox').forEach(cb => cb.checked = checked);
            updateCounter();
        }
    </script>
</x-app-layout>
