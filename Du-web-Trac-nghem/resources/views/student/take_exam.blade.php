<x-app-layout>
    <style>
        .sticky-top-header { position: sticky; top: 0; z-index: 40; }
        .sticky-sidebar { position: sticky; top: 80px; }
        .question-card { scroll-margin-top: 90px; }
    </style>

    <div class="bg-gray-100 min-h-screen pb-16">
        <!-- Sticky Header: Thông tin bài thi & Đồng hồ đếm ngược -->
        <div class="sticky-top-header bg-indigo-700 text-white shadow-md">
            <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-3 flex flex-wrap justify-between items-center gap-4">
                <div>
                    <h1 class="text-lg font-bold">{{ $exam->title }}</h1>
                    <div class="text-xs text-indigo-200">
                        Thí sinh: <strong>{{ Auth::user()->name }}</strong> (MSSV: {{ Auth::user()->code ?: Auth::user()->id }}) &bull; Tổng: {{ $questions->count() }} câu
                    </div>
                </div>

                <div class="flex items-center space-x-4">
                    <div class="flex items-center bg-indigo-900/80 px-4 py-2 rounded-lg border border-indigo-500 shadow-inner">
                        <span class="text-xs uppercase font-bold text-indigo-300 mr-3">Thời gian còn lại:</span>
                        <span id="countdown" class="text-2xl font-mono font-black text-amber-300">--:--:--</span>
                    </div>

                    <button type="button" onclick="confirmSubmit()" class="px-5 py-2.5 bg-red-600 hover:bg-red-700 text-white font-bold text-sm rounded-lg shadow-lg transition">
                        NỘP BÀI THI
                    </button>
                </div>
            </div>
        </div>

        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-8">
            <div class="flex flex-col lg:flex-row gap-8 items-start">

                <!-- Khu vực Câu hỏi (Bên trái) -->
                <div class="w-full lg:w-3/4 space-y-6">
                    <form id="examForm" action="{{ route('student.exams.submit', $exam_attempt->id) }}" method="POST">
                        @csrf

                        @foreach($questions as $index => $question)
                            <div id="q-{{ $index + 1 }}" class="bg-white rounded-xl shadow-sm border border-gray-200 p-6 question-card">
                                <div class="flex justify-between items-start mb-4 pb-3 border-b border-gray-100">
                                    <div class="flex items-center space-x-2">
                                        <span class="inline-flex items-center justify-center w-8 h-8 rounded-full bg-indigo-100 text-indigo-800 font-black text-sm">
                                            {{ $index + 1 }}
                                        </span>
                                        <span class="font-bold text-gray-800 text-base">Câu hỏi số {{ $index + 1 }}</span>
                                    </div>

                                    <!-- Nút cắm cờ xem lại -->
                                    <label class="flex items-center space-x-1.5 cursor-pointer text-xs font-semibold text-amber-600 hover:text-amber-800 bg-amber-50 px-2.5 py-1 rounded border border-amber-200">
                                        <input type="checkbox" class="flag-checkbox rounded text-amber-500 focus:ring-amber-400" data-qindex="{{ $index + 1 }}">
                                        <span>Đánh dấu xem lại</span>
                                    </label>
                                </div>

                                <div class="text-base text-gray-900 font-medium leading-relaxed mb-4">
                                    {{ $question->content }}
                                </div>

                                @if($question->image)
                                    <div class="my-4">
                                        <img src="{{ asset('storage/' . $question->image) }}" alt="Bản vẽ minh họa" class="max-h-72 rounded-lg border p-1 bg-gray-50 object-contain shadow-sm">
                                    </div>
                                @endif

                                <!-- Các phương án lựa chọn (Không chứa is_correct) -->
                                <div class="space-y-3 mt-4">
                                    @php
                                        $savedOptId = $savedAnswers[$question->id] ?? null;
                                        $letters = ['A', 'B', 'C', 'D', 'E'];
                                    @endphp

                                    @foreach($question->options as $optIdx => $option)
                                        @php
                                            $isChecked = ($savedOptId == $option->id);
                                        @endphp
                                        <label class="flex items-center p-3.5 rounded-lg border border-gray-200 hover:bg-indigo-50/50 hover:border-indigo-300 cursor-pointer transition {{ $isChecked ? 'bg-indigo-50 border-indigo-400 text-indigo-950 font-semibold' : 'bg-gray-50/50 text-gray-700' }}">
                                            <input type="radio" 
                                                   name="answers[{{ $question->id }}]" 
                                                   value="{{ $option->id }}"
                                                   data-qindex="{{ $index + 1 }}"
                                                   data-qid="{{ $question->id }}"
                                                   {{ $isChecked ? 'checked' : '' }}
                                                   class="answer-radio h-5 w-5 text-indigo-600 focus:ring-indigo-500 border-gray-300">
                                            <span class="ml-3 font-bold text-gray-500 w-5">{{ $letters[$optIdx] ?? '' }}.</span>
                                            <span class="ml-1 text-sm">{{ $option->content }}</span>
                                        </label>
                                    @endforeach
                                </div>

                                <!-- Thanh điều hướng câu trước/sau -->
                                <div class="flex justify-between items-center mt-6 pt-4 border-t border-gray-100 text-xs">
                                    @if($index > 0)
                                        <a href="#q-{{ $index }}" class="px-3 py-1.5 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded font-semibold transition">
                                            &larr; Câu trước (Câu {{ $index }})
                                        </a>
                                    @else
                                        <div></div>
                                    @endif

                                    @if($index < count($questions) - 1)
                                        <a href="#q-{{ $index + 2 }}" class="px-3 py-1.5 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded font-semibold transition">
                                            Câu tiếp theo (Câu {{ $index + 2 }}) &rarr;
                                        </a>
                                    @else
                                        <button type="button" onclick="confirmSubmit()" class="px-4 py-1.5 bg-red-600 hover:bg-red-700 text-white rounded font-bold transition">
                                            Nộp bài thi ngay &rarr;
                                        </button>
                                    @endif
                                </div>
                            </div>
                        @endforeach

                        <!-- Khối xác nhận nộp bài cuối cùng -->
                        <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-8 text-center mt-8">
                            <h3 class="text-xl font-bold text-gray-800 mb-2">Đã hoàn thành các câu hỏi của bài thi?</h3>
                            <p class="text-sm text-gray-500 max-w-md mx-auto mb-6">
                                Hãy kiểm tra lại bản đồ câu hỏi bên phải để đảm bảo không bỏ sót câu nào trước khi gửi bài.
                            </p>
                            <button type="button" onclick="confirmSubmit()" class="px-10 py-3.5 bg-red-600 hover:bg-red-700 text-white font-black text-base rounded-xl shadow-xl transition">
                                NỘP BÀI THI CHÍNH THỨC
                            </button>
                        </div>
                    </form>
                </div>

                <!-- Sidebar Bản đồ câu hỏi (Bên phải) -->
                <div class="w-full lg:w-1/4 sticky-sidebar space-y-4">
                    <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-5">
                        <h3 class="font-bold text-sm text-gray-800 mb-2 uppercase tracking-wider pb-2 border-b border-gray-100">
                            Bản đồ câu hỏi
                        </h3>

                        <!-- Chỉ số thống kê làm bài -->
                        <div class="flex justify-between text-xs py-2 mb-3 bg-gray-50 rounded px-3">
                            <span>Đã làm: <strong id="answeredCount" class="text-indigo-600">0</strong> / {{ $questions->count() }}</span>
                            <span>Chưa làm: <strong id="unansweredCount" class="text-amber-600">{{ $questions->count() }}</strong></span>
                        </div>

                        <!-- Lưới câu hỏi -->
                        <div class="grid grid-cols-5 gap-2 max-h-80 overflow-y-auto p-1">
                            @foreach($questions as $idx => $q)
                                <a href="#q-{{ $idx + 1 }}" id="map-btn-{{ $idx + 1 }}" 
                                   class="map-btn h-10 w-full flex items-center justify-center font-bold text-xs rounded-lg border transition border-gray-200 bg-gray-50 text-gray-600 hover:bg-gray-100">
                                    {{ $idx + 1 }}
                                </a>
                            @endforeach
                        </div>

                        <!-- Chú thích -->
                        <div class="text-xs text-gray-500 space-y-1.5 pt-4 border-t border-gray-100 mt-4">
                            <div class="flex items-center">
                                <span class="w-3.5 h-3.5 rounded bg-indigo-600 mr-2 inline-block"></span>
                                <span>Đã chọn đáp án</span>
                            </div>
                            <div class="flex items-center">
                                <span class="w-3.5 h-3.5 rounded bg-gray-100 border mr-2 inline-block"></span>
                                <span>Chưa chọn đáp án</span>
                            </div>
                            <div class="flex items-center">
                                <span class="w-3.5 h-3.5 rounded border-2 border-amber-400 bg-amber-100 mr-2 inline-block"></span>
                                <span>Đánh dấu xem lại</span>
                            </div>
                        </div>

                        <div class="mt-5 pt-4 border-t border-gray-100">
                            <button type="button" onclick="confirmSubmit()" class="w-full py-2.5 bg-red-600 hover:bg-red-700 text-white font-bold text-sm rounded-lg shadow transition">
                                Nộp bài thi
                            </button>
                        </div>
                    </div>
                </div>

            </div>
        </div>
    </div>

    <!-- Scripts: Countdown, Autosave, Question Map, Anti-Cheat -->
    <script>
        // 1. ĐỒNG HỒ ĐẾM NGƯỢC (Được tính toán chính xác từ Server)
        let timeLeft = {{ $timeLeft }}; // số giây còn lại do Backend trả về
        const countdownEl = document.getElementById('countdown');
        const formEl = document.getElementById('examForm');

        function updateCountdown() {
            if (timeLeft <= 0) {
                clearInterval(timerInterval);
                countdownEl.innerText = "HẾT GIỜ";
                alert("Đã hết thời gian làm bài! Hệ thống tự động nộp bài thi của bạn.");
                formEl.submit();
                return;
            }

            let h = Math.floor(timeLeft / 3600);
            let m = Math.floor((timeLeft % 3600) / 60);
            let s = timeLeft % 60;
            countdownEl.innerText = `${h.toString().padStart(2,'0')}:${m.toString().padStart(2,'0')}:${s.toString().padStart(2,'0')}`;
            timeLeft--;
        }

        let timerInterval = setInterval(updateCountdown, 1000);
        updateCountdown();

        // 2. BẢN ĐỒ CÂU HỎI & AUTOSAVE
        const totalQuestions = {{ $questions->count() }};

        function refreshStats() {
            const answered = document.querySelectorAll('.answer-radio:checked').length;
            document.getElementById('answeredCount').innerText = answered;
            document.getElementById('unansweredCount').innerText = totalQuestions - answered;
        }

        function setMapAnswered(qIndex, answered) {
            const btn = document.getElementById('map-btn-' + qIndex);
            if (!btn) return;
            if (answered) {
                btn.classList.add('bg-indigo-600', 'text-white', 'border-indigo-600');
                btn.classList.remove('bg-gray-50', 'text-gray-600');
            } else {
                btn.classList.remove('bg-indigo-600', 'text-white', 'border-indigo-600');
                btn.classList.add('bg-gray-50', 'text-gray-600');
            }
        }

        // Khởi tạo trạng thái ban đầu từ server
        document.querySelectorAll('.answer-radio:checked').forEach(radio => {
            const qIndex = radio.getAttribute('data-qindex');
            setMapAnswered(qIndex, true);
        });
        refreshStats();

        // Lắng nghe sự kiện chọn đáp án -> AUTOSAVE lên server
        document.querySelectorAll('.answer-radio').forEach(radio => {
            radio.addEventListener('change', function() {
                const qIndex = this.getAttribute('data-qindex');
                const qId = this.getAttribute('data-qid');
                const optId = this.value;

                setMapAnswered(qIndex, true);
                refreshStats();

                // Gửi request autosave
                fetch('{{ route('student.exams.autosave', $exam_attempt->id) }}', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-CSRF-TOKEN': '{{ csrf_token() }}'
                    },
                    body: JSON.stringify({ question_id: qId, option_id: optId })
                }).then(res => res.json()).catch(err => console.error('Lỗi autosave', err));
            });
        });

        // Đánh dấu cắm cờ
        document.querySelectorAll('.flag-checkbox').forEach(cb => {
            cb.addEventListener('change', function() {
                const qIndex = this.getAttribute('data-qindex');
                const btn = document.getElementById('map-btn-' + qIndex);
                if (!btn) return;
                if (this.checked) {
                    btn.classList.add('border-2', 'border-amber-400', 'bg-amber-100');
                } else {
                    btn.classList.remove('border-2', 'border-amber-400', 'bg-amber-100');
                }
            });
        });

        // 3. XÁC NHẬN NỘP BÀI
        function confirmSubmit() {
            const unanswered = document.getElementById('unansweredCount').innerText;
            let message = 'Bạn có chắc chắn muốn nộp bài thi? Không thể thay đổi đáp án sau khi đã nộp.';
            if (parseInt(unanswered) > 0) {
                message = `Cảnh báo: Bạn vẫn còn ${unanswered} câu chưa trả lời!\n\n` + message;
            }
            if (confirm(message)) {
                formEl.submit();
            }
        }

        // 4. CHỐNG GIAN LẬN
        document.addEventListener('contextmenu', e => e.preventDefault());
        document.addEventListener('copy', e => { e.preventDefault(); alert('Cảnh báo: Nghiêm cấm sao chép nội dung bài thi!'); });
        document.addEventListener('paste', e => e.preventDefault());

        // Theo dõi chuyển Tab
        document.addEventListener('visibilitychange', function() {
            if (document.hidden) {
                fetch('{{ route('student.exams.cheat', $exam_attempt->id) }}', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-CSRF-TOKEN': '{{ csrf_token() }}'
                    }
                }).then(res => res.json()).then(data => {
                    if (data && data.success) {
                        alert('CẢNH BÁO: Bạn vừa rời khỏi màn hình làm bài! Hệ thống đã ghi nhận vi phạm rời tab lần thứ ' + data.cheat_count + '. Cán bộ coi thi đã nhận được cảnh báo này!');
                    }
                }).catch(err => console.error(err));
            }
        });
    </script>
</x-app-layout>
