<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Phòng Đào tạo - Quản lý Điểm thi & Phúc khảo') }}
            </h2>
            <div class="flex space-x-3">
                <a href="{{ route('training.sessions.index') }}" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-md shadow transition">
                    📈 Xem bảng điểm theo ca
                </a>
                <a href="{{ route('training.regrades.index') }}" class="px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white text-xs font-semibold rounded-md shadow transition">
                    📑 Quản lý đơn phúc khảo
                </a>
            </div>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- 4 Thẻ thống kê Đào tạo -->
            <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-gray-400">Ca thi đã hoàn thành</span>
                    <span class="text-2xl font-black text-gray-800 block mt-1">{{ $stats['finished_sessions'] }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-amber-600">Ca thi chưa công bố điểm</span>
                    <span class="text-2xl font-black text-amber-700 block mt-1">{{ $stats['unpublish_sessions'] }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-emerald-600">Tổng bài thi đã chấm</span>
                    <span class="text-2xl font-black text-emerald-700 block mt-1">{{ $stats['total_graded_attempts'] }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-red-600">Đơn phúc khảo đang chờ</span>
                    <span class="text-2xl font-black text-red-700 block mt-1">{{ $stats['pending_regrades'] }}</span>
                </div>
            </div>

            <!-- Các ca thi cần công bố điểm -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800">Các ca thi đã kết thúc cần kiểm tra & công bố điểm</h3>
                    <a href="{{ route('training.sessions.index') }}" class="text-xs font-semibold text-indigo-600 hover:text-indigo-800">
                        Xem tất cả ca thi &rarr;
                    </a>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Ca thi</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-center font-semibold">Ngày thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Số bài nộp</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái công bố</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($sessionsToPublish as $s)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-bold text-gray-900">{{ $s->title }}</td>
                                    <td class="px-6 py-4 text-gray-600 font-medium">{{ $s->subject->name ?? 'N/A' }}</td>
                                    <td class="px-6 py-4 text-center font-mono text-gray-700">
                                        {{ $s->session_date ? \Carbon\Carbon::parse($s->session_date)->format('d/m/Y') : '' }}
                                    </td>
                                    <td class="px-6 py-4 text-center font-bold text-indigo-700">
                                        {{ $s->attempts->count() }} bài
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-amber-100 text-amber-800">
                                            Chưa công bố (Sinh viên chưa thấy điểm)
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        <a href="{{ route('training.sessions.scores', $s->id) }}" class="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded text-xs font-semibold shadow transition">
                                            Xem điểm & Công bố &rarr;
                                        </a>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="6" class="px-6 py-8 text-center text-gray-400">Không có ca thi nào đang chờ công bố điểm.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Đơn phúc khảo chờ xử lý -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6">
                <div class="flex justify-between items-center mb-4">
                    <h4 class="font-bold text-base text-gray-800">Đơn phúc khảo mới gửi từ Sinh viên</h4>
                    <a href="{{ route('training.regrades.index') }}" class="text-xs font-semibold text-indigo-600 hover:underline">Xem tất cả đơn &rarr;</a>
                </div>

                <div class="space-y-3">
                    @forelse($pendingRegrades as $rg)
                        <div class="p-4 bg-gray-50 border border-gray-200 rounded-lg flex items-center justify-between">
                            <div>
                                <div class="font-bold text-gray-900 text-sm">
                                    {{ $rg->student->name ?? 'Sinh viên' }} &bull; Môn: {{ $rg->subject->name ?? 'N/A' }}
                                </div>
                                <div class="text-xs text-gray-500 mt-1">Lý do: <em>"{{ $rg->reason }}"</em></div>
                                <div class="text-xs text-gray-400 mt-1 font-mono">Điểm hiện tại: <strong class="text-red-600">{{ $rg->examAttempt->total_score ?? '--' }}</strong></div>
                            </div>
                            <a href="{{ route('training.regrades.show', $rg->id) }}" class="px-3 py-1.5 bg-purple-600 hover:bg-purple-700 text-white rounded text-xs font-bold shadow transition">
                                Xử lý đơn &rarr;
                            </a>
                        </div>
                    @empty
                        <p class="text-sm text-gray-400 italic">Không có yêu cầu phúc khảo nào đang chờ.</p>
                    @endforelse
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
