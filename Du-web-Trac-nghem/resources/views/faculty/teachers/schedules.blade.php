<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Lịch Coi thi của Giảng viên trong Khoa') }}
            </h2>
            <a href="{{ route('faculty.sessions.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Lịch ca thi
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Tìm kiếm giảng viên -->
            <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm">
                <form action="{{ route('faculty.teachers.schedules') }}" method="GET" class="flex gap-4">
                    <input type="text" name="search" value="{{ request('search') }}" placeholder="Nhập tên giảng viên để tìm lịch..." class="flex-grow text-sm border-gray-300 rounded-md">
                    <button type="submit" class="px-5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-md shadow transition">
                        Tìm kiếm
                    </button>
                </form>
            </div>

            <!-- Bảng lịch coi thi -->
            <div class="space-y-4">
                @forelse($teachers as $teacher)
                    <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden p-6">
                        <div class="flex items-center justify-between pb-3 border-b border-gray-100 mb-3">
                            <div class="flex items-center space-x-3">
                                <div class="w-10 h-10 rounded-full bg-indigo-100 text-indigo-700 font-bold flex items-center justify-center">
                                    {{ substr($teacher->name, 0, 1) }}
                                </div>
                                <div>
                                    <h4 class="font-bold text-gray-900 text-base">{{ $teacher->name }}</h4>
                                    <div class="text-xs text-gray-500 font-mono">{{ $teacher->email }} &bull; {{ $teacher->code ?: 'Cán bộ' }}</div>
                                </div>
                            </div>
                            <span class="text-xs px-2.5 py-1 rounded-full font-bold bg-indigo-50 text-indigo-700 border border-indigo-200">
                                {{ $teacher->invigilatorAssignments->count() }} ca coi thi
                            </span>
                        </div>

                        @if($teacher->invigilatorAssignments->count() > 0)
                            <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3">
                                @foreach($teacher->invigilatorAssignments as $asgn)
                                    <div class="p-3 bg-gray-50 rounded-lg border border-gray-200 text-xs">
                                        <div class="font-bold text-gray-800 text-sm mb-1">{{ $asgn->session->title ?? 'N/A' }}</div>
                                        <div class="text-gray-600">Môn: {{ $asgn->session->subject->name ?? 'N/A' }}</div>
                                        <div class="text-gray-600 mt-1">
                                            📅 {{ $asgn->session->session_date ? \Carbon\Carbon::parse($asgn->session->session_date)->format('d/m/Y') : '' }}
                                            ({{ $asgn->session->start_time ?? '' }} - {{ $asgn->session->end_time ?? '' }})
                                        </div>
                                        <div class="mt-2 flex items-center justify-between">
                                            <span class="font-bold font-mono text-indigo-700 bg-white px-2 py-0.5 rounded border">
                                                Phòng: {{ $asgn->room->code ?? 'N/A' }}
                                            </span>
                                            <span class="text-gray-500 font-semibold">{{ $asgn->role_type === 'invigilator' ? 'Cán bộ chính' : 'Giám sát' }}</span>
                                        </div>
                                    </div>
                                @endforeach
                            </div>
                        @else
                            <p class="text-xs text-gray-400 italic">Cán bộ này hiện chưa được phân công ca thi nào.</p>
                        @endif
                    </div>
                @empty
                    <div class="bg-white rounded-xl border p-12 text-center text-gray-400">
                        Không tìm thấy cán bộ / giảng viên nào.
                    </div>
                @endforelse
            </div>

            @if($teachers->hasPages())
                <div class="p-4 bg-white rounded-xl border border-gray-200 shadow-sm">
                    {{ $teachers->links() }}
                </div>
            @endif

        </div>
    </div>
</x-app-layout>
