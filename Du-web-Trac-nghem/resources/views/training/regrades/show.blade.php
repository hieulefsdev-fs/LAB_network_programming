<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ __('Xử lý Đơn Phúc khảo #' . $regrade->id) }}
                </h2>
                <div class="text-xs text-gray-500 font-mono mt-0.5">
                    Sinh viên: {{ $regrade->student->name }} &bull; Môn: {{ $regrade->subject->name ?? 'N/A' }}
                </div>
            </div>
            <a href="{{ route('training.regrades.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Danh sách đơn
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Thông tin đơn & Form cập nhật -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <!-- Nội dung đơn từ sinh viên -->
                <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
                    <h3 class="font-bold text-base text-gray-800 mb-3 pb-2 border-b border-gray-100">
                        Thông tin yêu cầu phúc khảo
                    </h3>
                    <div class="space-y-3 text-sm">
                        <div>
                            <span class="text-xs text-gray-400 block font-bold uppercase">Lý do sinh viên đề nghị phúc khảo:</span>
                            <div class="mt-1 p-3 bg-amber-50 rounded border border-amber-200 text-amber-900 font-medium">
                                "{{ $regrade->reason }}"
                            </div>
                        </div>
                        <div class="grid grid-cols-2 gap-4 pt-2">
                            <div>
                                <span class="text-xs text-gray-400 block font-bold uppercase">Điểm ban đầu:</span>
                                <span class="text-2xl font-black text-gray-800">{{ number_format($regrade->old_score ?? $regrade->examAttempt->total_score, 2) }}</span>
                            </div>
                            <div>
                                <span class="text-xs text-gray-400 block font-bold uppercase">Điểm sau xử lý:</span>
                                <span class="text-2xl font-black text-emerald-700">{{ $regrade->new_score !== null ? number_format($regrade->new_score, 2) : 'Chưa đổi' }}</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Form xử lý của Phòng Đào tạo -->
                <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
                    <h3 class="font-bold text-base text-gray-800 mb-3 pb-2 border-b border-gray-100">
                        Quyết định xử lý phúc khảo
                    </h3>
                    <form action="{{ route('training.regrades.update', $regrade->id) }}" method="POST" class="space-y-4">
                        @csrf

                        <div>
                            <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Trạng thái phúc khảo <span class="text-red-500">*</span></label>
                            <select name="status" required class="w-full text-sm border-gray-300 rounded-md font-semibold">
                                <option value="PENDING" {{ $regrade->status == 'PENDING' ? 'selected' : '' }}>Chờ xử lý (PENDING)</option>
                                <option value="PROCESSING" {{ $regrade->status == 'PROCESSING' ? 'selected' : '' }}>Đang thụ lý kiểm tra (PROCESSING)</option>
                                <option value="ACCEPTED" {{ $regrade->status == 'ACCEPTED' ? 'selected' : '' }}>Chấp nhận điều chỉnh điểm (ACCEPTED)</option>
                                <option value="REJECTED" {{ $regrade->status == 'REJECTED' ? 'selected' : '' }}>Từ chối điều chỉnh (REJECTED)</option>
                                <option value="COMPLETED" {{ $regrade->status == 'COMPLETED' ? 'selected' : '' }}>Hoàn tất phúc khảo (COMPLETED)</option>
                            </select>
                        </div>

                        <div>
                            <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Điểm mới sau khi đối chiếu (Nếu chấp nhận)</label>
                            <input type="number" step="0.1" name="new_score" value="{{ old('new_score', $regrade->new_score) }}" min="0" max="10" placeholder="Nhập điểm mới (nếu có thay đổi)..." class="w-full text-sm border-gray-300 rounded-md">
                        </div>

                        <div>
                            <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Phản hồi của Hội đồng / Phòng Đào tạo <span class="text-red-500">*</span></label>
                            <textarea name="response_note" rows="3" required placeholder="Nhập kết quả rà soát, lý do chấp nhận hoặc giữ nguyên điểm..." class="w-full text-sm border-gray-300 rounded-md">{{ old('response_note', $regrade->response_note) }}</textarea>
                        </div>

                        <div class="flex justify-end pt-2">
                            <button type="submit" class="px-6 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-sm rounded-md shadow transition">
                                Lưu kết quả xử lý phúc khảo
                            </button>
                        </div>
                    </form>
                </div>
            </div>

            <!-- Đối chiếu chi tiết bài làm của sinh viên -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800">Đối chiếu chi tiết từng câu làm bài của sinh viên</h3>
                    <span class="text-xs text-gray-500">Đề: {{ $regrade->examAttempt->exam->title ?? '' }}</span>
                </div>

                <div class="p-6 divide-y divide-gray-200 space-y-6">
                    @php
                        $studentAnswersMap = $regrade->examAttempt->studentAnswers->keyBy('question_id');
                    @endphp

                    @forelse($regrade->examAttempt->exam->questions as $idx => $q)
                        @php
                            $ans = $studentAnswersMap[$q->id] ?? null;
                            $selectedOptionId = $ans ? $ans->question_option_id : null;
                        @endphp
                        <div class="pt-6 first:pt-0">
                            <div class="flex justify-between items-center mb-2">
                                <span class="font-bold text-sm text-gray-900">Câu {{ $idx + 1 }}: {{ $q->content }}</span>
                                <span class="px-2 py-0.5 rounded text-xs font-bold {{ $ans && $ans->is_correct ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800' }}">
                                    {{ $ans && $ans->is_correct ? 'Chấm ĐÚNG' : 'Chấm SAI / Chưa làm' }}
                                </span>
                            </div>

                            <div class="grid grid-cols-1 sm:grid-cols-2 gap-2 mt-2 text-xs">
                                @foreach($q->options as $opt)
                                    @php
                                        $isChosen = ($selectedOptionId == $opt->id);
                                        $isCorrect = $opt->is_correct;
                                    @endphp
                                    <div class="p-2.5 rounded border flex items-center justify-between
                                        {{ $isCorrect ? 'bg-emerald-50 border-emerald-400 font-bold text-emerald-900' : ($isChosen ? 'bg-red-50 border-red-300 text-red-800' : 'bg-gray-50 border-gray-200 text-gray-600') }}">
                                        <span>{{ $opt->content }}</span>
                                        <div class="space-x-1">
                                            @if($isChosen)
                                                <span class="px-1.5 py-0.5 rounded bg-blue-600 text-white font-semibold">SV chọn</span>
                                            @endif
                                            @if($isCorrect)
                                                <span class="px-1.5 py-0.5 rounded bg-emerald-600 text-white font-semibold">Đáp án đúng</span>
                                            @endif
                                        </div>
                                    </div>
                                @endforeach
                            </div>
                        </div>
                    @empty
                        <p class="text-center py-6 text-gray-400">Không tìm thấy chi tiết câu hỏi.</p>
                    @endforelse
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
