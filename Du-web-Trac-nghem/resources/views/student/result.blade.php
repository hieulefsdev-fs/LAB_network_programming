<x-app-layout>
    <x-slot name="header">
        <h2 class="font-semibold text-xl text-gray-800 leading-tight">
            {{ __('Kết Quả Bài Thi') }}
        </h2>
    </x-slot>

    <div class="py-12">
        <div class="max-w-4xl mx-auto sm:px-6 lg:px-8 space-y-6">
            <div class="bg-white overflow-hidden shadow-xl sm:rounded-lg">
                <div class="bg-indigo-600 p-8 text-center text-white">
                    <h1 class="text-3xl font-bold mb-2">Hoàn Thành Bài Thi!</h1>
                    <p class="text-indigo-100 text-lg">{{ $exam_attempt->exam->title }} (Môn: {{ $exam_attempt->exam->subject->name ?? '---' }})</p>
                    @if($exam_attempt->session)
                        <p class="text-indigo-200 text-sm mt-1">Ca thi: {{ $exam_attempt->session->name }} | Kỳ thi: {{ $exam_attempt->session->period->name ?? '---' }}</p>
                    @endif
                </div>
                
                <div class="p-8 text-center">
                    @if(!$isPublished)
                        <!-- Khi điểm CHƯA công bố -->
                        <div class="bg-amber-50 border-2 border-amber-300 rounded-2xl p-8 mb-8 text-left shadow-sm">
                            <div class="flex items-start">
                                <div class="p-3 bg-amber-100 text-amber-600 rounded-full mr-4 flex-shrink-0">
                                    <svg class="w-8 h-8" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"></path>
                                    </svg>
                                </div>
                                <div>
                                    <h3 class="text-xl font-bold text-amber-900 mb-2">Điểm thi đang chờ Phòng Đào tạo công bố</h3>
                                    <p class="text-amber-800 leading-relaxed mb-4">
                                        Hệ thống đã ghi nhận toàn bộ bài làm và thời gian nộp của bạn an toàn. Theo quy chế khảo thí, điểm số và chi tiết bài thi được bảo mật tuyệt đối cho đến khi Phòng Đào tạo hoàn tất công tác hậu kiểm và công bố kết quả toàn trường.
                                    </p>
                                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm bg-white p-4 rounded-xl border border-amber-200">
                                        <div><span class="text-gray-500">Trạng thái:</span> <span class="font-bold text-green-600">Đã nộp bài thành công</span></div>
                                        <div><span class="text-gray-500">Thời gian nộp:</span> <span class="font-bold text-gray-800">{{ \Carbon\Carbon::parse($exam_attempt->completed_at)->format('H:i:s d/m/Y') }}</span></div>
                                        <div><span class="text-gray-500">Mã bài thi:</span> <span class="font-mono text-gray-700">#ATT-{{ str_pad($exam_attempt->id, 5, '0', STR_PAD_LEFT) }}</span></div>
                                        <div><span class="text-gray-500">Công bố:</span> <span class="font-bold text-amber-600">Chưa mở công bố</span></div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="text-center">
                            <a href="{{ route('student.dashboard') }}" class="inline-flex items-center px-6 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-bold rounded-xl shadow transition">
                                <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18"></path></svg>
                                Quay về Bảng điều khiển Sinh viên
                            </a>
                        </div>
                    @else
                        <!-- Khi điểm ĐÃ ĐƯỢC công bố -->
                        <h2 class="text-xl text-gray-600 mb-4">Điểm số chính thức của bạn</h2>
                        <div class="inline-block bg-gradient-to-tr from-indigo-50 to-blue-50 border-4 border-indigo-200 rounded-full w-48 h-48 flex items-center justify-center mb-8 shadow-inner">
                            <div>
                                <span class="text-6xl font-black text-indigo-600">{{ number_format($exam_attempt->total_score, 2) }}</span>
                                <span class="block text-xs font-bold text-gray-400 mt-1">/ 10 ĐIỂM</span>
                            </div>
                        </div>

                        <div class="grid grid-cols-2 md:grid-cols-4 gap-4 max-w-2xl mx-auto text-left mb-8">
                            <div class="bg-gray-50 p-4 rounded-xl border">
                                <p class="text-xs text-gray-500 font-medium">Trạng thái</p>
                                <p class="font-bold text-green-600">Đã công bố</p>
                            </div>
                            <div class="bg-gray-50 p-4 rounded-xl border">
                                <p class="text-xs text-gray-500 font-medium">Thời gian nộp</p>
                                <p class="font-bold text-gray-800 text-sm">{{ \Carbon\Carbon::parse($exam_attempt->completed_at)->format('H:i d/m/Y') }}</p>
                            </div>
                            <div class="bg-gray-50 p-4 rounded-xl border">
                                <p class="text-xs text-gray-500 font-medium">Số lần cảnh báo</p>
                                <p class="font-bold {{ $exam_attempt->cheat_count > 0 ? 'text-amber-600' : 'text-gray-800' }}">{{ $exam_attempt->cheat_count }} lần</p>
                            </div>
                            <div class="bg-gray-50 p-4 rounded-xl border">
                                <p class="text-xs text-gray-500 font-medium">Kết quả xếp loại</p>
                                <p class="font-bold {{ $exam_attempt->total_score >= 5 ? 'text-indigo-600' : 'text-red-600' }}">
                                    {{ $exam_attempt->total_score >= 8.5 ? 'Giỏi / Xuất sắc' : ($exam_attempt->total_score >= 7.0 ? 'Khá' : ($exam_attempt->total_score >= 5.0 ? 'Đạt' : 'Không đạt')) }}
                                </p>
                            </div>
                        </div>

                        <!-- Chi tiết bài làm (Review) -->
                        @if($exam_attempt->exam && $exam_attempt->exam->questions)
                            <div class="mt-8 border-t pt-8 text-left">
                                <h3 class="text-2xl font-bold mb-6 text-gray-800 flex items-center">
                                    <svg class="w-6 h-6 mr-2 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path></svg>
                                    Chi Tiết Bài Làm & Đáp Án Đối Chiếu
                                </h3>
                                
                                @foreach($exam_attempt->exam->questions as $index => $question)
                                    @php
                                        $studentAnswer = $exam_attempt->studentAnswers ? $exam_attempt->studentAnswers->where('question_id', $question->id)->first() : null;
                                        $studentOptionId = $studentAnswer ? $studentAnswer->question_option_id : null;
                                        $isCorrect = $studentAnswer ? $studentAnswer->is_correct : false;
                                    @endphp

                                    <div class="mb-6 p-6 border rounded-xl {{ $isCorrect ? 'bg-green-50/70 border-green-200' : 'bg-red-50/70 border-red-200' }}">
                                        <div class="flex items-start mb-3">
                                            <span class="inline-block px-3 py-1 mr-3 rounded-lg text-sm font-bold text-white {{ $isCorrect ? 'bg-green-600' : 'bg-red-600' }}">
                                                Câu {{ $index + 1 }}
                                            </span>
                                            <div class="flex-1">
                                                <p class="text-base font-semibold text-gray-800 leading-relaxed">{{ $question->content }}</p>
                                                @if($question->image)
                                                    <div class="mt-3">
                                                        <img src="{{ asset('storage/' . $question->image) }}" alt="Hình ảnh bản vẽ đề bài" class="max-h-60 rounded border shadow-sm object-contain bg-white">
                                                    </div>
                                                @endif
                                            </div>
                                            @if($isCorrect)
                                                <span class="text-green-600 text-xl font-bold ml-2 flex items-center">
                                                    <svg class="w-6 h-6 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path></svg> Đúng
                                                </span>
                                            @else
                                                <span class="text-red-600 text-xl font-bold ml-2 flex items-center">
                                                    <svg class="w-6 h-6 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path></svg> Sai
                                                </span>
                                            @endif
                                        </div>

                                        <div class="space-y-2.5 pl-10">
                                            @foreach($question->options as $option)
                                                @php
                                                    $isSelected = ($option->id == $studentOptionId);
                                                    $classes = "p-3 border rounded-lg text-sm transition ";
                                                    if ($isSelected && $option->is_correct) {
                                                        $classes .= "bg-green-100 border-green-400 font-bold text-green-900";
                                                    } elseif ($isSelected && !$option->is_correct) {
                                                        $classes .= "bg-red-100 border-red-400 font-bold text-red-900";
                                                    } elseif (!$isSelected && $option->is_correct) {
                                                        $classes .= "bg-yellow-100 border-yellow-400 font-bold text-yellow-900";
                                                    } else {
                                                        $classes .= "bg-white text-gray-600 border-gray-200";
                                                    }
                                                @endphp
                                                <div class="{{ $classes }} flex items-center justify-between">
                                                    <div>
                                                        <span class="mr-2">{{ $isSelected ? '◉' : '○' }}</span>
                                                        {{ $option->content }}
                                                    </div>
                                                    
                                                    @if($isSelected && $option->is_correct)
                                                        <span class="text-xs bg-green-200 text-green-900 px-2 py-1 rounded font-bold">Lựa chọn của bạn (Đúng)</span>
                                                    @elseif($isSelected && !$option->is_correct)
                                                        <span class="text-xs bg-red-200 text-red-900 px-2 py-1 rounded font-bold">Lựa chọn của bạn (Sai)</span>
                                                    @elseif(!$isSelected && $option->is_correct)
                                                        <span class="text-xs bg-yellow-200 text-yellow-900 px-2 py-1 rounded font-bold">Đáp án chính xác</span>
                                                    @endif
                                                </div>
                                            @endforeach
                                        </div>

                                        @if($question->explanation)
                                            <div class="mt-3 pl-10 text-xs text-gray-600 bg-white/80 p-3 rounded-lg border border-gray-200">
                                                <span class="font-bold text-indigo-700">Giải thích chi tiết:</span> {{ $question->explanation }}
                                            </div>
                                        @endif
                                    </div>
                                @endforeach
                            </div>
                        @endif

                        <!-- Phần Đơn Phúc Khảo -->
                        <div class="mt-10 border-t pt-8 text-left">
                            <h3 class="text-xl font-bold text-gray-800 mb-4 flex items-center">
                                <svg class="w-6 h-6 mr-2 text-amber-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"></path></svg>
                                Yêu Cầu Phúc Khảo Bài Thi
                            </h3>

                            @if($exam_attempt->regradeRequest)
                                @php $req = $exam_attempt->regradeRequest; @endphp
                                <div class="bg-gray-50 border rounded-2xl p-6">
                                    <div class="flex items-center justify-between mb-4">
                                        <div>
                                            <span class="text-sm text-gray-500">Mã đơn phúc khảo:</span>
                                            <span class="font-mono font-bold text-gray-800">#REG-{{ $req->id }}</span>
                                            <span class="ml-4 text-xs text-gray-400">Gửi lúc: {{ $req->created_at->format('H:i d/m/Y') }}</span>
                                        </div>
                                        <div>
                                            @if($req->status === 'PENDING')
                                                <span class="px-3 py-1 bg-amber-100 text-amber-800 rounded-full font-bold text-xs">Chờ tiếp nhận</span>
                                            @elseif($req->status === 'PROCESSING')
                                                <span class="px-3 py-1 bg-blue-100 text-blue-800 rounded-full font-bold text-xs">Đang đối chiếu / chấm lại</span>
                                            @elseif($req->status === 'ACCEPTED')
                                                <span class="px-3 py-1 bg-green-100 text-green-800 rounded-full font-bold text-xs">Chấp thuận (Điểm mới: {{ $req->new_score }})</span>
                                            @elseif($req->status === 'REJECTED')
                                                <span class="px-3 py-1 bg-red-100 text-red-800 rounded-full font-bold text-xs">Từ chối thay đổi</span>
                                            @elseif($req->status === 'COMPLETED')
                                                <span class="px-3 py-1 bg-purple-100 text-purple-800 rounded-full font-bold text-xs">Đã hoàn tất</span>
                                            @endif
                                        </div>
                                    </div>
                                    <div class="text-sm text-gray-700 bg-white p-4 rounded-xl border mb-3">
                                        <p class="font-semibold text-gray-800 mb-1">Lý do phúc khảo của bạn:</p>
                                        <p>{{ $req->reason }}</p>
                                    </div>
                                    @if($req->response_note)
                                        <div class="text-sm bg-indigo-50 border border-indigo-200 p-4 rounded-xl text-indigo-950">
                                            <p class="font-bold text-indigo-900 mb-1 flex items-center">
                                                <svg class="w-4 h-4 mr-1 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
                                                Phản hồi từ Phòng Đào tạo (cập nhật lúc {{ $req->resolved_at ? \Carbon\Carbon::parse($req->resolved_at)->format('H:i d/m/Y') : '' }}):
                                            </p>
                                            <p>{{ $req->response_note }}</p>
                                        </div>
                                    @endif
                                </div>
                            @else
                                <form action="{{ route('student.exams.regrade', $exam_attempt->id) }}" method="POST" class="bg-gray-50 border rounded-2xl p-6">
                                    @csrf
                                    <div class="mb-4">
                                        <label for="reason" class="block text-sm font-semibold text-gray-700 mb-2">
                                            Nếu nhận thấy có sai sót trong kết quả đối chiếu, vui lòng nhập lý do và câu hỏi cụ thể cần phúc khảo:
                                        </label>
                                        <textarea id="reason" name="reason" rows="3" required placeholder="Ví dụ: Em nhận thấy câu số 4 đáp án đúng của hệ thống chưa khớp với giáo trình Kiến trúc Dân dụng chương 2..." class="w-full border-gray-300 rounded-xl shadow-sm focus:ring-indigo-500 focus:border-indigo-500 text-sm"></textarea>
                                        @error('reason')
                                            <p class="text-red-500 text-xs mt-1">{{ $message }}</p>
                                        @enderror
                                    </div>
                                    <div class="text-right">
                                        <button type="submit" onclick="return confirm('Bạn có chắc chắn muốn nộp đơn phúc khảo cho bài thi này?')" class="px-5 py-2.5 bg-amber-500 hover:bg-amber-600 text-white font-bold rounded-xl shadow transition text-sm">
                                            Nộp Đơn Phúc Khảo
                                        </button>
                                    </div>
                                </form>
                            @endif
                        </div>

                        <div class="text-center mt-10">
                            <a href="{{ route('student.dashboard') }}" class="bg-gray-800 hover:bg-gray-900 text-white font-bold py-3 px-8 rounded-xl shadow-lg text-base">
                                Quay lại Trang chủ Sinh viên
                            </a>
                        </div>
                    @endif
                </div>
            </div>
        </div>
    </div>
</x-app-layout>
