<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Quản lý Bảng điểm theo Ca thi') }}
            </h2>
            <a href="{{ route('training.regrades.index') }}" class="px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white text-xs font-semibold rounded-md shadow transition">
                📑 Quản lý đơn phúc khảo
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Bộ lọc ca thi -->
            <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm">
                <form action="{{ route('training.sessions.index') }}" method="GET" class="grid grid-cols-1 md:grid-cols-4 gap-4">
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
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Trạng thái công bố điểm</label>
                        <select name="is_published" class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Tất cả --</option>
                            <option value="1" {{ request('is_published') === '1' ? 'selected' : '' }}>Đã công bố điểm</option>
                            <option value="0" {{ request('is_published') === '0' ? 'selected' : '' }}>Chưa công bố điểm</option>
                        </select>
                    </div>

                    <div>
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Tiến độ ca thi</label>
                        <select name="status" class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Tất cả tiến độ --</option>
                            <option value="FINISHED" {{ request('status') == 'FINISHED' ? 'selected' : '' }}>Đã kết thúc</option>
                            <option value="IN_PROGRESS" {{ request('status') == 'IN_PROGRESS' ? 'selected' : '' }}>Đang thi</option>
                        </select>
                    </div>

                    <div class="flex items-end space-x-2">
                        <button type="submit" class="w-full px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Lọc danh sách
                        </button>
                        <a href="{{ route('training.sessions.index') }}" class="px-3 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-medium rounded-md transition">
                            Đặt lại
                        </a>
                    </div>
                </form>
            </div>

            <!-- Bảng ca thi -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Tên ca thi / Kỳ thi</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-center font-semibold">Ngày thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Bài nộp / Thí sinh</th>
                                <th class="px-6 py-3 text-center font-semibold">Công bố điểm</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($sessions as $session)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4">
                                        <div class="font-bold text-gray-900">{{ $session->title }}</div>
                                        <div class="text-xs text-gray-400">{{ $session->period->name ?? '' }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-gray-700 font-medium">
                                        {{ $session->subject->name ?? 'N/A' }}
                                    </td>
                                    <td class="px-6 py-4 text-center text-gray-700 font-mono">
                                        {{ $session->session_date ? \Carbon\Carbon::parse($session->session_date)->format('d/m/Y') : '' }}
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="font-bold text-indigo-700">{{ $session->attempts->count() }}</span>
                                        <span class="text-gray-400">/ {{ $session->candidates->count() }} SV</span>
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @if($session->is_scores_published)
                                            <span class="inline-flex px-2.5 py-0.5 rounded-full text-xs font-bold bg-green-100 text-green-800">
                                                ✅ Đã công bố
                                            </span>
                                        @else
                                            <span class="inline-flex px-2.5 py-0.5 rounded-full text-xs font-bold bg-amber-100 text-amber-800">
                                                🔒 Chưa công bố
                                            </span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        <a href="{{ route('training.sessions.scores', $session->id) }}" class="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded text-xs font-semibold shadow transition">
                                            Bảng điểm & Thống kê &rarr;
                                        </a>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="6" class="px-6 py-12 text-center text-gray-400">Không tìm thấy ca thi nào.</td>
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
