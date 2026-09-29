<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ $session->title }}
                </h2>
                <div class="text-xs text-gray-500 font-mono mt-0.5">
                    Kỳ thi: {{ $session->period->name ?? 'N/A' }} &bull; Môn: {{ $session->subject->name ?? 'N/A' }} &bull; Ngày: {{ $session->session_date ? \Carbon\Carbon::parse($session->session_date)->format('d/m/Y') : '' }} ({{ $session->start_time }} - {{ $session->end_time }})
                </div>
            </div>
            <div class="flex items-center space-x-3">
                <a href="{{ route('examination.sessions.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                    &larr; Danh sách ca
                </a>
                <a href="{{ route('examination.sessions.candidates', $session->id) }}" class="px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white text-xs font-semibold rounded-md shadow transition">
                    👥 Xếp sinh viên vào phòng
                </a>
            </div>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Banner điều khiển tiến độ Ca thi -->
            <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm flex flex-col md:flex-row items-center justify-between gap-4">
                <div>
                    <div class="flex items-center space-x-3">
                        <span class="text-xs uppercase font-bold text-gray-400">Trạng thái hiện tại:</span>
                        <span class="inline-flex px-3 py-1 rounded-full text-xs font-bold
                            @if($session->status === 'OPEN' || $session->status === 'IN_PROGRESS') bg-green-100 text-green-800 animate-pulse
                            @elseif($session->status === 'FINISHED') bg-gray-100 text-gray-800
                            @elseif($session->status === 'CANCELLED') bg-red-100 text-red-800
                            @else bg-blue-100 text-blue-800 @endif">
                            {{ $session->status }}
                        </span>
                    </div>
                    <p class="text-xs text-gray-500 mt-1">
                        Cập nhật trạng thái để mở cửa cho sinh viên vào phòng thi hoặc kết thúc ca thi.
                    </p>
                </div>

                <!-- Form đổi trạng thái ca thi -->
                <form action="{{ route('examination.sessions.update_status', $session->id) }}" method="POST" class="flex items-center space-x-2">
                    @csrf
                    <select name="status" class="text-sm border-gray-300 rounded-md font-semibold">
                        <option value="SCHEDULED" {{ $session->status === 'SCHEDULED' ? 'selected' : '' }}>Lên lịch (SCHEDULED)</option>
                        <option value="OPEN" {{ $session->status === 'OPEN' ? 'selected' : '' }}>Mở vào thi (OPEN)</option>
                        <option value="IN_PROGRESS" {{ $session->status === 'IN_PROGRESS' ? 'selected' : '' }}>Đang thi (IN_PROGRESS)</option>
                        <option value="FINISHED" {{ $session->status === 'FINISHED' ? 'selected' : '' }}>Kết thúc (FINISHED)</option>
                        <option value="CANCELLED" {{ $session->status === 'CANCELLED' ? 'selected' : '' }}>Hủy ca (CANCELLED)</option>
                    </select>
                    <button type="submit" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-md shadow transition">
                        Cập nhật tiến độ
                    </button>
                </form>
            </div>

            <!-- Thông tin đề thi & phòng thi -->
            <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
                <!-- Đề thi gắn kèm -->
                <div class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm">
                    <h4 class="text-xs font-bold uppercase text-gray-400 mb-2">Đề thi chính thức sử dụng</h4>
                    <div class="font-bold text-gray-900 text-base">{{ $session->exam->title ?? 'Chưa gắn đề thi' }}</div>
                    <div class="text-xs text-gray-500 font-mono mt-1">Mã đề: {{ $session->exam->code ?? 'N/A' }}</div>
                    <div class="mt-3 flex items-center justify-between text-xs text-emerald-700 bg-emerald-50 p-2 rounded">
                        <span>Trạng thái: <strong>{{ $session->exam->status_label ?? 'N/A' }}</strong></span>
                        <span>{{ $session->exam->questions->count() ?? 0 }} câu hỏi</span>
                    </div>
                </div>

                <!-- Bố trí phòng thi -->
                <div class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm">
                    <h4 class="text-xs font-bold uppercase text-gray-400 mb-2">Phòng thi được phân bổ</h4>
                    <div class="flex flex-wrap gap-2 mt-2">
                        @foreach($session->rooms as $room)
                            <div class="p-2 bg-gray-50 rounded border text-xs font-medium">
                                <span class="font-bold text-gray-800">{{ $room->code }}</span>
                                <span class="text-gray-500">({{ $room->capacity }} máy)</span>
                            </div>
                        @endforeach
                    </div>
                    <div class="text-xs text-gray-500 mt-3">
                        Tổng sức chứa ca thi: <strong class="text-indigo-600">{{ $totalCapacity }} thí sinh</strong>
                    </div>
                </div>

                <!-- Cán bộ coi thi đã phân công -->
                <div class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm">
                    <h4 class="text-xs font-bold uppercase text-gray-400 mb-2">Cán bộ coi thi (Khoa phân công)</h4>
                    <div class="space-y-1 mt-2 text-xs">
                        @forelse($session->invigilatorAssignments as $assign)
                            <div class="flex justify-between py-1 border-b border-gray-100 last:border-none">
                                <span class="font-bold text-gray-800">{{ $assign->user->name }}</span>
                                <span class="text-gray-500">Phòng {{ $assign->room->code ?? '' }}</span>
                            </div>
                        @empty
                            <p class="text-gray-400 italic">Chưa có phân công coi thi từ Khoa.</p>
                        @endforelse
                    </div>
                </div>
            </div>

            <!-- Danh sách thí sinh dự thi -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <div>
                        <h3 class="font-bold text-base text-gray-800">Danh sách thí sinh trong ca thi ({{ $session->candidates->count() }} thí sinh)</h3>
                        <span class="text-xs text-gray-500">Tối đa {{ $totalCapacity }} thí sinh theo sức chứa phòng</span>
                    </div>
                    <a href="{{ route('examination.sessions.candidates', $session->id) }}" class="text-xs font-semibold text-purple-600 hover:text-purple-800">
                        + Xếp thêm thí sinh &rarr;
                    </a>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">STT</th>
                                <th class="px-6 py-3 text-left font-semibold">MSSV / Mã sinh viên</th>
                                <th class="px-6 py-3 text-left font-semibold">Họ và tên</th>
                                <th class="px-6 py-3 text-center font-semibold">Phòng thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Số báo danh / Chỗ</th>
                                <th class="px-6 py-3 text-center font-semibold">Điểm danh</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($session->candidates as $idx => $cand)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-3 text-gray-400 font-mono">{{ $idx + 1 }}</td>
                                    <td class="px-6 py-3 font-mono font-bold text-gray-700">{{ $cand->student->code ?? 'SV' . $cand->student_id }}</td>
                                    <td class="px-6 py-3 font-medium text-gray-900">{{ $cand->student->name }}</td>
                                    <td class="px-6 py-3 text-center font-bold text-indigo-700">{{ $cand->room->code ?? 'N/A' }}</td>
                                    <td class="px-6 py-3 text-center font-mono">{{ $cand->seat_number ?: '--' }}</td>
                                    <td class="px-6 py-3 text-center">
                                        <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-semibold
                                            @if($cand->check_in_status === 'checked_in') bg-green-100 text-green-800
                                            @elseif($cand->check_in_status === 'absent') bg-red-100 text-red-800
                                            @elseif($cand->check_in_status === 'disqualified') bg-gray-200 text-gray-800
                                            @else bg-yellow-100 text-yellow-800 @endif">
                                            {{ $cand->check_in_label }}
                                        </span>
                                    </td>
                                    <td class="px-6 py-3 text-right">
                                        <form action="{{ route('examination.sessions.remove_candidate', [$session->id, $cand->id]) }}" method="POST" onsubmit="return confirm('Hủy thí sinh này khỏi ca thi?');">
                                            @csrf
                                            @method('DELETE')
                                            <button type="submit" class="text-xs text-red-500 hover:text-red-700 font-semibold">Hủy xếp</button>
                                        </form>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="7" class="px-6 py-12 text-center text-gray-400">
                                        Chưa có thí sinh nào được xếp vào ca thi này.
                                        <a href="{{ route('examination.sessions.candidates', $session->id) }}" class="text-indigo-600 underline font-semibold ml-1">Xếp sinh viên ngay</a>
                                    </td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
