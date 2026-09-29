<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ __('Bảng điểm & Thống kê kết quả thi') }}
                </h2>
                <div class="text-xs text-gray-500 font-mono mt-0.5">
                    Ca thi: {{ $session->title }} &bull; Môn: {{ $session->subject->name ?? 'N/A' }} &bull; Ngày: {{ $session->session_date ? \Carbon\Carbon::parse($session->session_date)->format('d/m/Y') : '' }}
                </div>
            </div>
            <div class="flex items-center space-x-3">
                <a href="{{ route('training.sessions.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                    &larr; Danh sách ca thi
                </a>

                <!-- Nút công bố điểm / Hủy công bố -->
                <form action="{{ route('training.sessions.toggle_publish', $session->id) }}" method="POST" onsubmit="return confirm('{{ $session->is_scores_published ? 'Bạn có chắc chắn muốn THU HỒI công bố điểm? Sinh viên sẽ không còn nhìn thấy điểm số nữa.' : 'Bạn có chắc chắn muốn CÔNG BỐ ĐIỂM chính thức? Toàn bộ thí sinh sẽ nhận được thông báo và xem được điểm số.' }}');">
                    @csrf
                    @if($session->is_scores_published)
                        <button type="submit" class="px-4 py-2 bg-amber-600 hover:bg-amber-700 text-white text-xs font-bold rounded-md shadow transition">
                            🔒 Thu hồi công bố điểm
                        </button>
                    @else
                        <button type="submit" class="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold rounded-md shadow-md transition">
                            📢 CÔNG BỐ ĐIỂM CHÍNH THỨC
                        </button>
                    @endif
                </form>
            </div>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Banner trạng thái công bố điểm -->
            <div class="p-4 rounded-xl border flex items-center justify-between {{ $session->is_scores_published ? 'bg-emerald-50 border-emerald-300 text-emerald-900' : 'bg-amber-50 border-amber-300 text-amber-900' }}">
                <div class="flex items-center space-x-3">
                    <span class="text-2xl">{{ $session->is_scores_published ? '📢' : '🔒' }}</span>
                    <div>
                        <div class="font-bold text-sm">
                            Trạng thái công bố: {{ $session->is_scores_published ? 'ĐÃ CÔNG BỐ CHÍNH THỨC' : 'CHƯA CÔNG BỐ ĐIỂM' }}
                        </div>
                        <div class="text-xs opacity-80">
                            {{ $session->is_scores_published ? 'Sinh viên trong ca thi đã có thể xem điểm và nộp đơn phúc khảo nếu có nhu cầu.' : 'Sinh viên hiện KHÔNG thể nhìn thấy điểm số này. Vui lòng rà soát kỹ bảng điểm trước khi nhấn "Công bố điểm chính thức".' }}
                        </div>
                    </div>
                </div>
            </div>

            <!-- Thống kê phân tích điểm (8 chỉ số yêu cầu) -->
            <div class="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-8 gap-3">
                <div class="bg-white rounded-xl border border-gray-200 p-3 shadow-sm text-center">
                    <span class="text-xs font-bold text-gray-400 uppercase">Thí sinh</span>
                    <span class="text-xl font-black text-gray-800 block mt-1">{{ $totalCandidates }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-3 shadow-sm text-center">
                    <span class="text-xs font-bold text-emerald-600 uppercase">Dự thi</span>
                    <span class="text-xl font-black text-emerald-600 block mt-1">{{ $attendedCandidates }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-3 shadow-sm text-center">
                    <span class="text-xs font-bold text-red-500 uppercase">Vắng thi</span>
                    <span class="text-xl font-black text-red-600 block mt-1">{{ $absentCandidates }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-3 shadow-sm text-center">
                    <span class="text-xs font-bold text-indigo-600 uppercase">Điểm TB</span>
                    <span class="text-xl font-black text-indigo-700 block mt-1">{{ $avgScore }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-3 shadow-sm text-center">
                    <span class="text-xs font-bold text-purple-600 uppercase">Điểm cao nhất</span>
                    <span class="text-xl font-black text-purple-700 block mt-1">{{ $maxScore }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-3 shadow-sm text-center">
                    <span class="text-xs font-bold text-gray-500 uppercase">Điểm thấp nhất</span>
                    <span class="text-xl font-black text-gray-600 block mt-1">{{ $minScore }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-3 shadow-sm text-center">
                    <span class="text-xs font-bold text-green-600 uppercase">Tỷ lệ đạt</span>
                    <span class="text-xl font-black text-green-700 block mt-1">{{ $passRate }}%</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-3 shadow-sm text-center">
                    <span class="text-xs font-bold text-red-600 uppercase">Không đạt</span>
                    <span class="text-xl font-black text-red-700 block mt-1">{{ $failedCount }}</span>
                </div>
            </div>

            <!-- Phổ điểm (Score Distribution) -->
            <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
                <h4 class="font-bold text-base text-gray-800 mb-4">Phổ điểm ca thi (Phân bố mức điểm)</h4>
                <div class="grid grid-cols-1 md:grid-cols-5 gap-3 text-center">
                    <div class="p-3 bg-red-50 rounded-lg border border-red-200">
                        <span class="text-xs font-bold text-red-700">Dưới 3.0 điểm (Yếu kém)</span>
                        <span class="text-2xl font-black text-red-800 block mt-1">{{ $scoreDistribution['under_3'] }} SV</span>
                    </div>
                    <div class="p-3 bg-amber-50 rounded-lg border border-amber-200">
                        <span class="text-xs font-bold text-amber-700">3.0 - 4.9 điểm (Chưa đạt)</span>
                        <span class="text-2xl font-black text-amber-800 block mt-1">{{ $scoreDistribution['from_3_to_5'] }} SV</span>
                    </div>
                    <div class="p-3 bg-blue-50 rounded-lg border border-blue-200">
                        <span class="text-xs font-bold text-blue-700">5.0 - 6.9 điểm (Trung bình)</span>
                        <span class="text-2xl font-black text-blue-800 block mt-1">{{ $scoreDistribution['from_5_to_7'] }} SV</span>
                    </div>
                    <div class="p-3 bg-indigo-50 rounded-lg border border-indigo-200">
                        <span class="text-xs font-bold text-indigo-700">7.0 - 8.4 điểm (Khá)</span>
                        <span class="text-2xl font-black text-indigo-800 block mt-1">{{ $scoreDistribution['from_7_to_85'] }} SV</span>
                    </div>
                    <div class="p-3 bg-emerald-50 rounded-lg border border-emerald-200">
                        <span class="text-xs font-bold text-emerald-700">8.5 - 10.0 điểm (Giỏi/Xuất sắc)</span>
                        <span class="text-2xl font-black text-emerald-800 block mt-1">{{ $scoreDistribution['above_85'] }} SV</span>
                    </div>
                </div>
            </div>

            <!-- Bảng điểm chi tiết từng sinh viên -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800">Bảng kết quả làm bài của từng sinh viên</h3>
                    <span class="text-xs text-gray-500 font-mono">Đề: {{ $session->exam->title ?? '' }}</span>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">STT</th>
                                <th class="px-6 py-3 text-left font-semibold">MSSV / Mã</th>
                                <th class="px-6 py-3 text-left font-semibold">Họ và tên</th>
                                <th class="px-6 py-3 text-center font-semibold">Thời gian nộp</th>
                                <th class="px-6 py-3 text-center font-semibold">Cảnh báo Tab</th>
                                <th class="px-6 py-3 text-center font-semibold">Kết quả</th>
                                <th class="px-6 py-3 text-right font-semibold">Điểm số (Thang 10)</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($attempts as $idx => $att)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 text-gray-400 font-mono">{{ $idx + 1 }}</td>
                                    <td class="px-6 py-4 font-mono font-bold text-gray-700">{{ $att->student->code ?: 'SV' . $att->student_id }}</td>
                                    <td class="px-6 py-4 font-medium text-gray-900">{{ $att->student->name }}</td>
                                    <td class="px-6 py-4 text-center text-xs text-gray-500 font-mono">
                                        {{ $att->completed_at ? \Carbon\Carbon::parse($att->completed_at)->format('H:i:s d/m/Y') : 'Đang làm' }}
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @if($att->cheat_count > 0)
                                            <span class="text-xs font-bold text-red-600 bg-red-50 px-2 py-0.5 rounded">
                                                {{ $att->cheat_count }} lần rời Tab
                                            </span>
                                        @else
                                            <span class="text-xs text-gray-400">0</span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @if($att->total_score >= 5.0)
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-green-100 text-green-800">
                                                Đạt
                                            </span>
                                        @else
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-red-100 text-red-800">
                                                Không đạt
                                            </span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-right font-black text-lg {{ $att->total_score >= 5 ? 'text-indigo-700' : 'text-red-600' }}">
                                        {{ number_format($att->total_score, 2) }}
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="7" class="px-6 py-12 text-center text-gray-400">Chưa có bài thi nào được nộp cho ca này.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
