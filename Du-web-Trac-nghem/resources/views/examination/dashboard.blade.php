<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Phòng Khảo thí - Tổ chức & Quản lý Kỳ thi') }}
            </h2>
            <div class="flex space-x-3">
                <a href="{{ route('examination.periods.create') }}" class="px-3 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-md shadow transition">
                    + Tạo kỳ thi
                </a>
                <a href="{{ route('examination.sessions.create') }}" class="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded-md shadow transition">
                    + Tạo ca thi mới
                </a>
            </div>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Thống kê chính -->
            <div class="grid grid-cols-1 md:grid-cols-5 gap-4">
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-gray-400">Kỳ thi sắp tới</span>
                    <span class="text-2xl font-black text-indigo-700 block mt-1">{{ $stats['upcoming_periods'] }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-blue-500">Ca thi hôm nay</span>
                    <span class="text-2xl font-black text-blue-700 block mt-1">{{ $stats['today_sessions'] }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-emerald-500">Phòng thi sẵn sàng</span>
                    <span class="text-2xl font-black text-emerald-700 block mt-1">{{ $stats['active_rooms'] }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-purple-500">Tổng lượt thí sinh</span>
                    <span class="text-2xl font-black text-purple-700 block mt-1">{{ $stats['total_candidates'] }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-red-500">Sự cố đang xử lý</span>
                    <span class="text-2xl font-black text-red-700 block mt-1">{{ $stats['total_incidents'] }}</span>
                </div>
            </div>

            <!-- Các ca thi diễn ra hôm nay -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800">Lịch ca thi hôm nay ({{ date('d/m/Y') }})</h3>
                    <a href="{{ route('examination.sessions.index') }}" class="text-xs font-semibold text-indigo-600 hover:text-indigo-800">
                        Xem tất cả ca thi &rarr;
                    </a>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Tên ca thi</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-center font-semibold">Khung giờ</th>
                                <th class="px-6 py-3 text-center font-semibold">Phòng thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Số thí sinh</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái ca</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($todaySessions as $s)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-bold text-gray-900">{{ $s->title }}</td>
                                    <td class="px-6 py-4 text-gray-600 font-medium">{{ $s->subject->name ?? 'N/A' }}</td>
                                    <td class="px-6 py-4 text-center font-mono text-gray-700">
                                        {{ $s->start_time }} - {{ $s->end_time }}
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @foreach($s->rooms as $r)
                                            <span class="inline-block px-2 py-0.5 rounded text-xs bg-gray-100 border text-gray-700 mr-1">{{ $r->code }}</span>
                                        @endforeach
                                    </td>
                                    <td class="px-6 py-4 text-center font-bold text-purple-700">
                                        {{ $s->candidates->count() }} SV
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex px-2.5 py-0.5 rounded-full text-xs font-bold
                                            @if($s->status === 'OPEN' || $s->status === 'IN_PROGRESS') bg-green-100 text-green-800 animate-pulse
                                            @elseif($s->status === 'FINISHED') bg-gray-100 text-gray-800
                                            @elseif($s->status === 'CANCELLED') bg-red-100 text-red-800
                                            @else bg-blue-100 text-blue-800 @endif">
                                            {{ $s->status }}
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        <a href="{{ route('examination.sessions.show', $s->id) }}" class="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded text-xs font-semibold shadow transition">
                                            Theo dõi ca thi &rarr;
                                        </a>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="7" class="px-6 py-8 text-center text-gray-400">Hôm nay không có ca thi nào theo lịch.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Sự cố đang mở & Kỳ thi sắp tới -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <!-- Sự cố thi gần đây -->
                <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6">
                    <h4 class="font-bold text-base text-red-800 mb-4 flex items-center">
                        <span class="mr-2">🚨</span> Sự cố phòng thi cần xử lý
                    </h4>
                    <div class="space-y-3">
                        @forelse($recentIncidents as $inc)
                            <div class="p-3 bg-red-50 border border-red-200 rounded-lg text-xs text-red-900">
                                <div class="flex justify-between font-bold">
                                    <span>{{ $inc->title }}</span>
                                    <span class="font-mono text-gray-500">{{ $inc->created_at->format('H:i d/m') }}</span>
                                </div>
                                <div class="mt-1 text-gray-700">{{ $inc->description }}</div>
                                <div class="mt-2 text-gray-500 font-semibold">
                                    Phòng: {{ $inc->room->code ?? '' }} &bull; Người lập: {{ $inc->reporter->name ?? '' }}
                                </div>
                            </div>
                        @empty
                            <p class="text-sm text-gray-400 italic">Không có sự cố nào được ghi nhận.</p>
                        @endforelse
                    </div>
                </div>

                <!-- Danh sách kỳ thi gần nhất -->
                <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6">
                    <div class="flex justify-between items-center mb-4">
                        <h4 class="font-bold text-base text-gray-800">Các kỳ thi</h4>
                        <a href="{{ route('examination.periods.index') }}" class="text-xs font-semibold text-indigo-600 hover:underline">Quản lý kỳ thi &rarr;</a>
                    </div>
                    <div class="space-y-3">
                        @forelse($upcomingPeriods as $p)
                            <div class="p-3 bg-gray-50 border border-gray-200 rounded-lg flex items-center justify-between">
                                <div>
                                    <div class="font-bold text-sm text-gray-800">{{ $p->name }}</div>
                                    <div class="text-xs text-gray-500">Năm học: {{ $p->academic_year }} &bull; {{ $p->semester }}</div>
                                </div>
                                <span class="px-2 py-1 text-xs rounded font-semibold bg-indigo-50 text-indigo-700">
                                    {{ $p->status }}
                                </span>
                            </div>
                        @empty
                            <p class="text-sm text-gray-400 italic">Chưa có kỳ thi nào.</p>
                        @endforelse
                    </div>
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
