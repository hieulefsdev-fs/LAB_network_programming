<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Lịch Ca thi cần bố trí Cán bộ Coi thi') }}
            </h2>
            <a href="{{ route('faculty.teachers.schedules') }}" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-md shadow transition">
                👨‍🏫 Xem lịch coi thi từng Giảng viên
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Bảng danh sách ca thi -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Tên ca thi</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-center font-semibold">Ngày thi & Khung giờ</th>
                                <th class="px-6 py-3 text-center font-semibold">Phòng thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Cán bộ coi thi</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($sessions as $session)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-bold text-gray-900">{{ $session->title }}</td>
                                    <td class="px-6 py-4 text-gray-600 font-medium">{{ $session->subject->name ?? 'N/A' }}</td>
                                    <td class="px-6 py-4 text-center">
                                        <div class="font-bold text-gray-800">{{ $session->session_date ? \Carbon\Carbon::parse($session->session_date)->format('d/m/Y') : '' }}</div>
                                        <div class="text-xs text-gray-500 font-mono">{{ $session->start_time }} - {{ $session->end_time }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @foreach($session->rooms as $r)
                                            <span class="inline-block px-2 py-0.5 rounded text-xs bg-gray-100 border text-gray-700 mr-1">{{ $r->code }}</span>
                                        @endforeach
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex px-2.5 py-0.5 rounded-full text-xs font-bold {{ $session->invigilatorAssignments->count() >= $session->rooms->count() ? 'bg-green-100 text-green-800' : 'bg-amber-100 text-amber-800' }}">
                                            {{ $session->invigilatorAssignments->count() }} / {{ $session->rooms->count() }} phòng
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        <a href="{{ route('faculty.sessions.assign', $session->id) }}" class="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded text-xs font-semibold shadow transition">
                                            Phân công cán bộ &rarr;
                                        </a>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="6" class="px-6 py-12 text-center text-gray-400">Không có ca thi nào cần bố trí.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>

                @if($sessions->hasPages())
                    <div class="p-4 border-t border-gray-200 bg-gray-50">
                        {{ $sessions->links() }}
                    </div>
                @endif
            </div>

        </div>
    </div>
</x-app-layout>
