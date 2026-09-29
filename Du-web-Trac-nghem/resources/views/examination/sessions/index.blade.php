<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Quản lý Ca thi & Lên lịch thi') }}
            </h2>
            <a href="{{ route('examination.sessions.create') }}" class="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded-md shadow transition">
                + Lên lịch ca thi mới
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Bộ lọc ca thi -->
            <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm">
                <form action="{{ route('examination.sessions.index') }}" method="GET" class="grid grid-cols-1 md:grid-cols-4 gap-4">
                    <div>
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Kỳ thi</label>
                        <select name="period_id" class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Tất cả kỳ thi --</option>
                            @foreach($periods as $p)
                                <option value="{{ $p->id }}" {{ request('period_id') == $p->id ? 'selected' : '' }}>
                                    {{ $p->name }}
                                </option>
                            @endforeach
                        </select>
                    </div>

                    <div>
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Môn học</label>
                        <select name="subject_id" class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Tất cả môn học --</option>
                            @foreach($subjects as $subj)
                                <option value="{{ $subj->id }}" {{ request('subject_id') == $subj->id ? 'selected' : '' }}>
                                    [{{ $subj->code }}] {{ $subj->name }}
                                </option>
                            @endforeach
                        </select>
                    </div>

                    <div>
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Trạng thái ca thi</label>
                        <select name="status" class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Tất cả trạng thái --</option>
                            <option value="SCHEDULED" {{ request('status') == 'SCHEDULED' ? 'selected' : '' }}>Đã lên lịch (SCHEDULED)</option>
                            <option value="OPEN" {{ request('status') == 'OPEN' ? 'selected' : '' }}>Đang mở vào thi (OPEN)</option>
                            <option value="IN_PROGRESS" {{ request('status') == 'IN_PROGRESS' ? 'selected' : '' }}>Đang làm bài (IN_PROGRESS)</option>
                            <option value="FINISHED" {{ request('status') == 'FINISHED' ? 'selected' : '' }}>Đã kết thúc (FINISHED)</option>
                            <option value="CANCELLED" {{ request('status') == 'CANCELLED' ? 'selected' : '' }}>Đã hủy (CANCELLED)</option>
                        </select>
                    </div>

                    <div class="flex items-end space-x-2">
                        <button type="submit" class="w-full px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Lọc ca thi
                        </button>
                        <a href="{{ route('examination.sessions.index') }}" class="px-3 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-medium rounded-md transition">
                            Đặt lại
                        </a>
                    </div>
                </form>
            </div>

            <!-- Bảng danh sách ca thi -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Tên ca thi / Kỳ thi</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học & Đề thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Ngày thi & Giờ thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Phòng thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Thí sinh</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($sessions as $session)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4">
                                        <div class="font-bold text-gray-900">{{ $session->title }}</div>
                                        <div class="text-xs text-indigo-600 font-medium">{{ $session->period->name ?? 'N/A' }}</div>
                                    </td>
                                    <td class="px-6 py-4">
                                        <div class="text-gray-800 font-semibold">{{ $session->subject->name ?? 'N/A' }}</div>
                                        <div class="text-xs text-gray-400 font-mono">Đề: {{ $session->exam->title ?? 'Chưa gắn đề' }} ({{ $session->exam->code ?? '' }})</div>
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <div class="font-bold text-gray-800">{{ $session->session_date ? \Carbon\Carbon::parse($session->session_date)->format('d/m/Y') : '' }}</div>
                                        <div class="text-xs text-gray-500 font-mono">{{ $session->start_time }} - {{ $session->end_time }} ({{ $session->duration_minutes }}p)</div>
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @foreach($session->rooms as $r)
                                            <span class="inline-block px-2 py-0.5 rounded text-xs bg-gray-100 border text-gray-700 font-medium mr-1">{{ $r->code }}</span>
                                        @endforeach
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <a href="{{ route('examination.sessions.candidates', $session->id) }}" class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-bold bg-purple-100 text-purple-800 hover:bg-purple-200">
                                            {{ $session->candidates_count }} SV (Xếp &rarr;)
                                        </a>
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex px-2.5 py-1 rounded-full text-xs font-bold
                                            @if($session->status === 'OPEN' || $session->status === 'IN_PROGRESS') bg-green-100 text-green-800 border border-green-200 animate-pulse
                                            @elseif($session->status === 'FINISHED') bg-gray-100 text-gray-700
                                            @elseif($session->status === 'CANCELLED') bg-red-100 text-red-800
                                            @else bg-blue-100 text-blue-800 border border-blue-200 @endif">
                                            {{ $session->status }}
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-right space-x-1 whitespace-nowrap">
                                        <a href="{{ route('examination.sessions.show', $session->id) }}" class="px-3 py-1.5 bg-indigo-50 text-indigo-700 hover:bg-indigo-100 rounded text-xs font-semibold border border-indigo-200 transition">
                                            Chi tiết / Trạng thái
                                        </a>
                                        <a href="{{ route('examination.sessions.edit', $session->id) }}" class="px-2 py-1.5 text-xs text-blue-600 hover:text-blue-800 font-semibold">
                                            Sửa
                                        </a>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="7" class="px-6 py-12 text-center text-gray-400">Chưa có ca thi nào được lên lịch.</td>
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
