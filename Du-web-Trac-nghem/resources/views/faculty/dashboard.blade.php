<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Khoa - Phân công Cán bộ Coi thi & Giám sát') }}
            </h2>
            <a href="{{ route('faculty.teachers.schedules') }}" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-md shadow transition">
                👨‍🏫 Xem lịch coi thi Giảng viên
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Thống kê Khoa -->
            <div class="grid grid-cols-1 md:grid-cols-3 gap-5">
                <div class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm">
                    <span class="text-xs uppercase font-bold text-gray-400">Ca thi của Khoa</span>
                    <span class="text-3xl font-extrabold text-indigo-700 block mt-1">{{ count($sessions) }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm">
                    <span class="text-xs uppercase font-bold text-emerald-600">Giảng viên / Giám sát thuộc Khoa</span>
                    <span class="text-3xl font-extrabold text-emerald-700 block mt-1">{{ $teachersCount }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm">
                    <span class="text-xs uppercase font-bold text-purple-600">Lượt phân công coi thi</span>
                    <span class="text-3xl font-extrabold text-purple-700 block mt-1">{{ $assignmentsCount }}</span>
                </div>
            </div>

            <!-- Các ca thi cần bố trí người coi thi -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800">Lịch ca thi nhận từ Phòng Khảo thí</h3>
                    <a href="{{ route('faculty.sessions.index') }}" class="text-xs font-semibold text-indigo-600 hover:text-indigo-800">
                        Xem tất cả ca thi &rarr;
                    </a>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Tên ca thi</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-center font-semibold">Ngày thi & Giờ thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Số phòng thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Cán bộ đã phân công</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($sessions as $s)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-bold text-gray-900">{{ $s->title }}</td>
                                    <td class="px-6 py-4 text-gray-600 font-medium">{{ $s->subject->name ?? 'N/A' }}</td>
                                    <td class="px-6 py-4 text-center">
                                        <div class="font-bold text-gray-800">{{ $s->session_date ? \Carbon\Carbon::parse($s->session_date)->format('d/m/Y') : '' }}</div>
                                        <div class="text-xs text-gray-500">{{ $s->start_time }} - {{ $s->end_time }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-center font-bold text-gray-700">
                                        {{ $s->rooms->count() }} phòng
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex px-2.5 py-0.5 rounded-full text-xs font-bold {{ $s->invigilatorAssignments->count() >= $s->rooms->count() ? 'bg-green-100 text-green-800' : 'bg-amber-100 text-amber-800' }}">
                                            {{ $s->invigilatorAssignments->count() }} / {{ $s->rooms->count() }} phòng
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        <a href="{{ route('faculty.sessions.assign', $s->id) }}" class="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded text-xs font-semibold shadow transition">
                                            Phân công cán bộ &rarr;
                                        </a>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="6" class="px-6 py-8 text-center text-gray-400">Chưa có ca thi nào cần bố trí coi thi.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
