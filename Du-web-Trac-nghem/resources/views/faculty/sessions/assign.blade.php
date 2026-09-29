<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ __('Bố trí Cán bộ Coi thi: ' . $session->title) }}
                </h2>
                <div class="text-xs text-gray-500 font-mono mt-0.5">
                    Môn: {{ $session->subject->name ?? 'N/A' }} &bull; Ngày: {{ $session->session_date ? \Carbon\Carbon::parse($session->session_date)->format('d/m/Y') : '' }} ({{ $session->start_time }} - {{ $session->end_time }})
                </div>
            </div>
            <a href="{{ route('faculty.sessions.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Quay lại danh sách
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Cảnh báo chống trùng lịch tự động -->
            <div class="p-4 bg-blue-50 border-l-4 border-blue-500 rounded-r-lg text-xs text-blue-900 flex items-center justify-between">
                <span>
                    🛡️ <strong>Chống trùng lịch thông minh:</strong> Hệ thống tự động kiểm tra và ngăn chặn phân công một cán bộ vào hai ca thi bị trùng khung giờ trong cùng ngày.
                </span>
            </div>

            <!-- Bảng phân công hiện tại -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800">Cán bộ coi thi đã được phân công theo phòng</h3>
                    <span class="text-xs font-bold text-indigo-600">{{ $session->invigilatorAssignments->count() }} cán bộ</span>
                </div>

                <div class="divide-y divide-gray-100 p-6 space-y-4">
                    @forelse($session->rooms as $room)
                        @php
                            $roomAssignments = $session->invigilatorAssignments->where('exam_room_id', $room->id);
                        @endphp
                        <div class="pt-4 first:pt-0 flex flex-col md:flex-row md:items-center justify-between gap-4">
                            <div>
                                <span class="font-mono font-bold text-base text-indigo-700 bg-indigo-50 px-2.5 py-1 rounded border border-indigo-200">
                                    {{ $room->code }}
                                </span>
                                <span class="font-bold text-gray-800 ml-2">{{ $room->name }}</span>
                                <span class="text-xs text-gray-500 ml-1">({{ $room->capacity }} máy)</span>
                            </div>

                            <div class="flex-grow md:ml-8">
                                @if($roomAssignments->count() > 0)
                                    <div class="flex flex-wrap gap-2">
                                        @foreach($roomAssignments as $asgn)
                                            <span class="inline-flex items-center px-3 py-1 rounded-full text-xs font-semibold bg-emerald-50 text-emerald-800 border border-emerald-200">
                                                👤 {{ $asgn->user->name }} ({{ $asgn->role_type === 'invigilator' ? 'Coi thi' : 'Giám sát' }})
                                                <form action="{{ route('faculty.sessions.remove_assignment', [$session->id, $asgn->id]) }}" method="POST" class="inline ml-2" onsubmit="return confirm('Hủy phân công này?');">
                                                    @csrf
                                                    @method('DELETE')
                                                    <button type="submit" class="text-red-500 hover:text-red-700 font-black">&times;</button>
                                                </form>
                                            </span>
                                        @endforeach
                                    </div>
                                @else
                                    <span class="text-xs text-amber-600 font-semibold bg-amber-50 px-2 py-1 rounded border border-amber-200">
                                        ⚠️ Chưa có cán bộ coi thi
                                    </span>
                                @endif
                            </div>
                        </div>
                    @empty
                        <p class="text-gray-400 italic">Ca thi này chưa có phòng thi nào.</p>
                    @endforelse
                </div>
            </div>

            <!-- Form phân công mới -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6 sm:p-8">
                <h3 class="font-bold text-base text-gray-800 mb-4 pb-2 border-b border-gray-100">
                    Phân công Cán bộ coi thi vào phòng
                </h3>

                <form action="{{ route('faculty.sessions.store_assignment', $session->id) }}" method="POST" class="grid grid-cols-1 md:grid-cols-3 gap-4 items-end">
                    @csrf

                    <div>
                        <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Chọn phòng thi <span class="text-red-500">*</span></label>
                        <select name="exam_room_id" required class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Chọn phòng --</option>
                            @foreach($session->rooms as $room)
                                <option value="{{ $room->id }}">{{ $room->code }} - {{ $room->name }}</option>
                            @endforeach
                        </select>
                    </div>

                    <div>
                        <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Cán bộ / Giảng viên Khoa <span class="text-red-500">*</span></label>
                        <select name="user_id" required class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Chọn cán bộ --</option>
                            @foreach($availableTeachers as $t)
                                <option value="{{ $t->id }}">
                                    {{ $t->name }} ({{ $t->role_name }})
                                </option>
                            @endforeach
                        </select>
                    </div>

                    <div class="flex space-x-2">
                        <div class="flex-grow">
                            <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Vai trò</label>
                            <select name="role_type" class="w-full text-sm border-gray-300 rounded-md">
                                <option value="invigilator">Cán bộ coi thi chính</option>
                                <option value="supervisor">Giám sát hành lang</option>
                            </select>
                        </div>
                        <div>
                            <label class="block text-xs font-bold text-transparent uppercase mb-1">Thao tác</label>
                            <button type="submit" class="px-5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold text-sm rounded-md shadow transition whitespace-nowrap">
                                + Phân công
                            </button>
                        </div>
                    </div>
                </form>
            </div>

        </div>
    </div>
</x-app-layout>
