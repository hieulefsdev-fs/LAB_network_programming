<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Trang chủ Sinh viên') }}
            </h2>
            <div class="text-xs text-gray-500 font-mono">
                MSSV: {{ Auth::user()->code ?: 'Chưa cập nhật' }} &bull; {{ Auth::user()->name }}
            </div>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Thông báo quan trọng cho sinh viên -->
            @if($notifications->count() > 0)
                <div class="bg-indigo-50 border-l-4 border-indigo-500 p-4 rounded-r-xl shadow-sm">
                    <h3 class="font-bold text-sm text-indigo-900 mb-2 flex items-center">
                        <span class="mr-2">🔔</span> Thông báo mới nhất
                    </h3>
                    <div class="space-y-1 text-xs text-indigo-800">
                        @foreach($notifications as $noti)
                            <div class="flex justify-between py-1 border-b border-indigo-100 last:border-none">
                                <div>
                                    <strong>{{ $noti->title }}:</strong> {{ $noti->content }}
                                </div>
                                <span class="text-indigo-400 font-mono">{{ $noti->created_at->format('H:i d/m') }}</span>
                            </div>
                        @endforeach
                    </div>
                </div>
            @endif

            <!-- 1. LỊCH THI ĐƯỢC PHÂN CÔNG (CHỈ hiển thị ca thi mà SV được xếp vào) -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800 flex items-center">
                        <span class="mr-2">📚</span> Lịch thi chính thức của bạn
                    </h3>
                    <span class="text-xs text-gray-500">Được phân công bởi Phòng Khảo thí</span>
                </div>

                <div class="p-6">
                    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
                        @forelse($myCandidates as $cand)
                            @php
                                $session = $cand->session;
                                $now = \Carbon\Carbon::now();
                                $today = \Carbon\Carbon::today()->toDateString();
                                $sessionDate = $session->session_date ? \Carbon\Carbon::parse($session->session_date)->toDateString() : '';
                                $nowTime = $now->format('H:i:s');
                                
                                $isToday = ($today === $sessionDate);
                                $isTimeStarted = ($nowTime >= $session->start_time);
                                $isTimeEnded = ($nowTime > $session->end_time);

                                $canEnter = false;
                                $statusBadge = '';

                                if ($cand->check_in_status === 'disqualified') {
                                    $statusBadge = '<span class="text-xs bg-red-100 text-red-800 px-2 py-0.5 rounded font-bold">Không đủ ĐK thi</span>';
                                } elseif ($session->status === 'FINISHED' || ($isToday && $isTimeEnded && $session->status !== 'IN_PROGRESS')) {
                                    $statusBadge = '<span class="text-xs bg-gray-100 text-gray-700 px-2 py-0.5 rounded font-bold">Ca thi đã kết thúc</span>';
                                } elseif ($session->status === 'OPEN' || $session->status === 'IN_PROGRESS') {
                                    if ($isToday && $isTimeStarted) {
                                        $canEnter = true;
                                        $statusBadge = '<span class="text-xs bg-green-100 text-green-800 px-2 py-0.5 rounded font-bold animate-pulse">Đang mở vào thi</span>';
                                    } else {
                                        $statusBadge = '<span class="text-xs bg-blue-100 text-blue-800 px-2 py-0.5 rounded font-bold">Sắp diễn ra</span>';
                                    }
                                } else {
                                    $statusBadge = '<span class="text-xs bg-blue-100 text-blue-800 px-2 py-0.5 rounded font-bold">Lên lịch: ' . $session->status . '</span>';
                                }
                            @endphp

                            <div class="border rounded-xl p-5 shadow-sm hover:shadow-md transition flex flex-col justify-between {{ $canEnter ? 'border-green-400 bg-green-50/20' : 'border-gray-200' }}">
                                <div>
                                    <div class="flex justify-between items-start mb-2">
                                        <span class="text-xs font-bold font-mono text-indigo-700 bg-indigo-50 px-2 py-0.5 rounded border border-indigo-200">
                                            Phòng: {{ $cand->room->code ?? 'N/A' }}
                                        </span>
                                        {!! $statusBadge !!}
                                    </div>

                                    <h4 class="font-bold text-gray-900 text-base mb-1">{{ $session->title }}</h4>
                                    <p class="text-xs text-gray-600 mb-2">Môn học: <strong class="text-gray-800">{{ $session->subject->name ?? 'N/A' }}</strong></p>

                                    <div class="space-y-1 text-xs text-gray-500 bg-gray-50 p-3 rounded-lg mb-4">
                                        <div>📅 Ngày thi: <strong class="text-gray-700">{{ $session->session_date ? \Carbon\Carbon::parse($session->session_date)->format('d/m/Y') : '' }}</strong></div>
                                        <div>⏰ Khung giờ: <strong class="text-gray-700">{{ $session->start_time }} - {{ $session->end_time }}</strong> ({{ $session->duration_minutes }} phút)</div>
                                        <div>🪑 SBD / Vị trí ngồi: <strong class="text-purple-700 font-mono font-bold">{{ $cand->seat_number ?: 'Chưa xếp' }}</strong></div>
                                    </div>
                                </div>

                                <div>
                                    @if($canEnter)
                                        <form action="{{ route('student.sessions.start', $session->id) }}" method="POST">
                                            @csrf
                                            <button type="submit" class="w-full py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-sm rounded-lg shadow-md transition flex items-center justify-center">
                                                <span>Vào phòng thi ngay</span> &rarr;
                                            </button>
                                        </form>
                                    @else
                                        <button disabled class="w-full py-2.5 bg-gray-200 text-gray-400 font-bold text-sm rounded-lg cursor-not-allowed">
                                            Chưa tới giờ thi
                                        </button>
                                    @endif
                                </div>
                            </div>
                        @empty
                            <div class="col-span-3 text-center py-8 text-gray-400">
                                Bạn hiện không có lịch thi nào được xếp.
                            </div>
                        @endforelse
                    </div>
                </div>
            </div>

            <!-- 2. LỊCH SỬ THI & KẾT QUẢ ĐÃ CÔNG BỐ -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800 flex items-center">
                        <span class="mr-2">🕒</span> Kết quả thi & Lịch sử làm bài
                    </h3>
                    <span class="text-xs text-amber-700 font-medium">
                        * Điểm số chỉ hiển thị sau khi Phòng Đào tạo công bố chính thức
                    </span>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Tên bài thi / Môn học</th>
                                <th class="px-6 py-3 text-left font-semibold">Thời gian nộp</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái bài làm</th>
                                <th class="px-6 py-3 text-center font-semibold">Điểm số (Thang 10)</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($attempts as $att)
                                @php
                                    $isPub = $att->isScorePublished();
                                @endphp
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4">
                                        <div class="font-bold text-gray-900">{{ $att->exam->title ?? 'Bài thi' }}</div>
                                        <div class="text-xs text-gray-500 font-medium">{{ $att->exam->subject->name ?? 'N/A' }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-xs text-gray-500 font-mono">
                                        {{ $att->completed_at ? \Carbon\Carbon::parse($att->completed_at)->format('H:i:s d/m/Y') : 'Đang làm dở' }}
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @if(in_array($att->status, ['submitted', 'auto_submitted']))
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-semibold bg-green-100 text-green-800">
                                                Đã nộp bài
                                            </span>
                                        @else
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-semibold bg-amber-100 text-amber-800 animate-pulse">
                                                Đang làm bài
                                            </span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @if($isPub)
                                            <span class="font-black text-base {{ $att->total_score >= 5 ? 'text-emerald-700' : 'text-red-600' }}">
                                                {{ number_format($att->total_score, 2) }}
                                            </span>
                                        @else
                                            <span class="text-xs font-semibold text-gray-400 bg-gray-100 px-2 py-1 rounded">
                                                🔒 Chờ công bố
                                            </span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        @if(in_array($att->status, ['submitted', 'auto_submitted']))
                                            <a href="{{ route('student.exams.result', $att->id) }}" class="text-xs px-3 py-1.5 bg-indigo-50 text-indigo-700 hover:bg-indigo-100 rounded font-semibold transition">
                                                Chi tiết kết quả &rarr;
                                            </a>
                                        @else
                                            <a href="{{ route('student.exams.take', $att->id) }}" class="text-xs px-3 py-1.5 bg-emerald-600 text-white hover:bg-emerald-700 rounded font-semibold transition">
                                                Tiếp tục làm &rarr;
                                            </a>
                                        @endif
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="5" class="px-6 py-8 text-center text-gray-400">Bạn chưa tham gia bài thi nào.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- 3. THI THỬ / LUYỆN TẬP TỰ DO -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6">
                <h3 class="font-bold text-base text-gray-800 mb-2 flex items-center">
                    <span class="mr-2">🎯</span> Khu vực Ôn luyện & Thi thử
                </h3>
                <p class="text-xs text-gray-500 mb-4">Làm bài luyện tập trắc nghiệm ngẫu nhiên từ ngân hàng câu hỏi để kiểm tra kiến thức.</p>

                <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-4 gap-3">
                    @foreach($practiceSubjects as $subj)
                        <div class="p-4 border rounded-xl bg-gray-50 hover:bg-white hover:border-indigo-300 transition flex flex-col justify-between">
                            <div>
                                <div class="font-bold text-sm text-gray-900">{{ $subj->name }}</div>
                                <div class="text-xs text-gray-500 font-mono mt-0.5">{{ $subj->code }}</div>
                            </div>
                            <form action="{{ route('student.practice.start', $subj->id) }}" method="POST" class="mt-3">
                                @csrf
                                <button type="submit" class="w-full py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded text-xs font-semibold shadow transition">
                                    Luyện tập ngay
                                </button>
                            </form>
                        </div>
                    @endforeach
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
