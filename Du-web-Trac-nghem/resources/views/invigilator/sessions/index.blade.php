<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Danh sách Ca thi được Phân công Coi thi') }}
            </h2>
            <a href="{{ route('invigilator.dashboard') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Bàn làm việc
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8">
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Tên ca thi / Kỳ thi</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-center font-semibold">Phòng thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Ngày thi & Giờ thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Vai trò</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái ca</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($assignments as $asgn)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4">
                                        <div class="font-bold text-gray-900">{{ $asgn->session->title ?? 'N/A' }}</div>
                                        <div class="text-xs text-gray-400">{{ $asgn->session->period->name ?? '' }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-gray-700 font-medium">
                                        {{ $asgn->session->subject->name ?? 'N/A' }}
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="font-mono font-bold text-indigo-700 bg-indigo-50 px-2.5 py-1 rounded border border-indigo-200">
                                            {{ $asgn->room->code ?? 'N/A' }}
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <div class="font-bold text-gray-800">{{ $asgn->session->session_date ? \Carbon\Carbon::parse($asgn->session->session_date)->format('d/m/Y') : '' }}</div>
                                        <div class="text-xs text-gray-500 font-mono">{{ $asgn->session->start_time ?? '' }} - {{ $asgn->session->end_time ?? '' }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-center text-xs font-semibold">
                                        {{ $asgn->role_type === 'invigilator' ? 'Coi thi chính' : 'Giám sát hành lang' }}
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold
                                            @if($asgn->session->status === 'OPEN' || $asgn->session->status === 'IN_PROGRESS') bg-green-100 text-green-800 animate-pulse
                                            @elseif($asgn->session->status === 'FINISHED') bg-gray-100 text-gray-800
                                            @else bg-blue-100 text-blue-800 @endif">
                                            {{ $asgn->session->status ?? 'N/A' }}
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        <a href="{{ route('invigilator.sessions.monitor', [$asgn->session->id, $asgn->room->id]) }}" class="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded text-xs font-semibold shadow transition">
                                            Vào phòng giám sát &rarr;
                                        </a>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="7" class="px-6 py-12 text-center text-gray-400">Bạn chưa được phân công ca coi thi nào.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>

                @if($assignments->hasPages())
                    <div class="p-4 border-t border-gray-200 bg-gray-50">
                        {{ $assignments->links() }}
                    </div>
                @endif
            </div>
        </div>
    </div>
</x-app-layout>
