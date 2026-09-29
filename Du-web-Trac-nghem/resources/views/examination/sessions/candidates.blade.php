<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ __('Xếp Sinh viên vào Ca thi & Phòng thi') }}
                </h2>
                <div class="text-xs text-gray-500 font-mono mt-0.5">
                    Ca thi: {{ $session->title }} &bull; Môn: {{ $session->subject->name ?? 'N/A' }}
                </div>
            </div>
            <a href="{{ route('examination.sessions.show', $session->id) }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Xem ca thi
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Thông tin sức chứa từng phòng trong ca -->
            <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                @foreach($session->rooms as $room)
                    @php
                        $assignedCount = $session->candidates->where('exam_room_id', $room->id)->count();
                        $remaining = $room->capacity - $assignedCount;
                    @endphp
                    <div class="bg-white rounded-xl border {{ $remaining <= 0 ? 'border-red-300 bg-red-50' : 'border-gray-200' }} p-4 shadow-sm">
                        <div class="flex justify-between items-center">
                            <span class="font-bold text-gray-900 text-base">{{ $room->code }}</span>
                            <span class="text-xs px-2 py-0.5 rounded font-semibold {{ $remaining <= 0 ? 'bg-red-200 text-red-800' : 'bg-emerald-100 text-emerald-800' }}">
                                {{ $remaining <= 0 ? 'Đã kín chỗ' : "Còn $remaining chỗ" }}
                            </span>
                        </div>
                        <div class="mt-2 text-xs text-gray-500">
                            Đã xếp: <strong class="text-gray-800">{{ $assignedCount }}</strong> / {{ $room->capacity }} máy tối đa
                        </div>
                        <!-- Progress bar -->
                        <div class="w-full bg-gray-200 rounded-full h-2 mt-2">
                            <div class="bg-indigo-600 h-2 rounded-full" style="width: {{ min(100, round(($assignedCount / max(1, $room->capacity)) * 100)) }}%"></div>
                        </div>
                    </div>
                @endforeach
            </div>

            <!-- Form chọn phòng và sinh viên -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden p-6">
                <form action="{{ route('examination.sessions.assign_candidates', $session->id) }}" method="POST">
                    @csrf

                    <div class="mb-6 max-w-md">
                        <label class="block text-sm font-bold text-gray-700 mb-1">
                            Chọn phòng thi muốn xếp thí sinh vào <span class="text-red-500">*</span>
                        </label>
                        <select name="exam_room_id" required class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Chọn phòng thi --</option>
                            @foreach($session->rooms as $room)
                                @php
                                    $assignedCount = $session->candidates->where('exam_room_id', $room->id)->count();
                                    $remaining = $room->capacity - $assignedCount;
                                @endphp
                                <option value="{{ $room->id }}" {{ $remaining <= 0 ? 'disabled' : '' }}>
                                    {{ $room->code }} - {{ $room->name }} (Còn {{ $remaining }} / {{ $room->capacity }} chỗ)
                                </option>
                            @endforeach
                        </select>
                    </div>

                    <div class="border-t border-gray-200 pt-4">
                        <div class="flex justify-between items-center mb-3">
                            <h4 class="font-bold text-gray-800 text-sm">
                                Danh sách sinh viên chưa xếp vào ca này ({{ $availableStudents->count() }} sinh viên):
                            </h4>
                            <div class="space-x-2 text-xs font-semibold">
                                <button type="button" onclick="toggleAll(true)" class="text-indigo-600 hover:underline">Chọn tất cả</button>
                                <span class="text-gray-300">|</span>
                                <button type="button" onclick="toggleAll(false)" class="text-red-600 hover:underline">Bỏ chọn</button>
                            </div>
                        </div>

                        <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3 max-h-96 overflow-y-auto p-2 border rounded-lg bg-gray-50">
                            @forelse($availableStudents as $student)
                                <label class="flex items-center p-3 rounded-lg border border-gray-200 bg-white hover:bg-indigo-50 cursor-pointer transition">
                                    <input type="checkbox" name="student_ids[]" value="{{ $student->id }}" class="student-cb h-4 w-4 text-indigo-600 rounded border-gray-300">
                                    <div class="ml-3 text-xs">
                                        <div class="font-bold text-gray-900">{{ $student->name }}</div>
                                        <div class="text-gray-500 font-mono">{{ $student->code ?: $student->email }}</div>
                                    </div>
                                </label>
                            @empty
                                <div class="col-span-3 text-center py-8 text-gray-400">
                                    Tất cả sinh viên trong hệ thống đã được xếp vào ca thi này.
                                </div>
                            @endforelse
                        </div>
                    </div>

                    <div class="flex justify-end space-x-3 pt-6 border-t border-gray-100 mt-6">
                        <a href="{{ route('examination.sessions.show', $session->id) }}" class="px-5 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-semibold rounded-md transition">
                            Hủy bỏ
                        </a>
                        <button type="submit" class="px-6 py-2.5 bg-purple-600 hover:bg-purple-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Lưu và xếp sinh viên vào phòng
                        </button>
                    </div>
                </form>
            </div>

        </div>
    </div>

    <script>
        function toggleAll(checked) {
            document.querySelectorAll('.student-cb').forEach(cb => cb.checked = checked);
        }
    </script>
</x-app-layout>
