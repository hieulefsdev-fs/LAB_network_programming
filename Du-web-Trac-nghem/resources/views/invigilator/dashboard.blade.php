<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Cán bộ Giám sát & Coi thi') }}
            </h2>
            <a href="{{ route('invigilator.sessions.index') }}" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-md shadow transition">
                📋 Tất cả ca thi được phân công
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Thống kê Giám sát -->
            <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-gray-400">Tổng ca coi thi</span>
                    <span class="text-2xl font-black text-indigo-700 block mt-1">{{ count($assignments) }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-emerald-600">Ca thi hôm nay</span>
                    <span class="text-2xl font-black text-emerald-700 block mt-1">{{ count($todayAssignments) }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-red-600">Biên bản vi phạm đã lập</span>
                    <span class="text-2xl font-black text-red-700 block mt-1">{{ $myViolationsCount }}</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm">
                    <span class="text-xs uppercase font-bold text-amber-600">Biên bản sự cố đã lập</span>
                    <span class="text-2xl font-black text-amber-700 block mt-1">{{ $myIncidentsCount }}</span>
                </div>
            </div>

            <!-- Các ca thi hôm nay của bạn -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800">Lịch coi thi hôm nay ({{ date('d/m/Y') }})</h3>
                </div>

                <div class="p-6 divide-y divide-gray-100 space-y-4">
                    @forelse($todayAssignments as $asgn)
                        <div class="pt-4 first:pt-0 flex flex-col md:flex-row md:items-center justify-between gap-4">
                            <div>
                                <div class="flex items-center space-x-2">
                                    <span class="font-mono font-bold text-sm text-indigo-700 bg-indigo-50 px-2.5 py-1 rounded border border-indigo-200">
                                        Phòng: {{ $asgn->room->code }}
                                    </span>
                                    <span class="font-bold text-gray-900 text-base">{{ $asgn->session->title ?? 'N/A' }}</span>
                                    <span class="text-xs px-2 py-0.5 rounded font-semibold bg-gray-100 text-gray-700">
                                        {{ $asgn->role_type === 'invigilator' ? 'Coi thi chính' : 'Giám sát' }}
                                    </span>
                                </div>
                                <div class="text-xs text-gray-500 mt-1">
                                    Môn: <strong class="text-gray-700">{{ $asgn->session->subject->name ?? 'N/A' }}</strong> &bull;
                                    Khung giờ: <strong class="text-gray-700">{{ $asgn->session->start_time }} - {{ $asgn->session->end_time }}</strong> &bull;
                                    Trạng thái ca: <strong>{{ $asgn->session->status ?? '' }}</strong>
                                </div>
                            </div>

                            <a href="{{ route('invigilator.sessions.monitor', [$asgn->session->id, $asgn->room->id]) }}" class="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded text-xs font-bold shadow transition text-center">
                                Vào phòng giám sát thi &rarr;
                            </a>
                        </div>
                    @empty
                        <p class="text-gray-400 italic text-center py-6">Hôm nay bạn không có lịch coi thi nào.</p>
                    @endforelse
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
