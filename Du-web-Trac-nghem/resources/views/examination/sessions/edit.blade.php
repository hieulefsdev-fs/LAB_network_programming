<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Chỉnh sửa Ca thi: ' . $session->title) }}
            </h2>
            <a href="{{ route('examination.sessions.show', $session->id) }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Chi tiết ca thi
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-4xl mx-auto sm:px-6 lg:px-8">
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6 sm:p-8">
                <form action="{{ route('examination.sessions.update', $session->id) }}" method="POST" class="space-y-6">
                    @csrf
                    @method('PUT')

                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Kỳ thi trực thuộc <span class="text-red-500">*</span></label>
                            <select name="examination_period_id" required class="w-full text-sm border-gray-300 rounded-md">
                                @foreach($periods as $p)
                                    <option value="{{ $p->id }}" {{ old('examination_period_id', $session->examination_period_id) == $p->id ? 'selected' : '' }}>
                                        {{ $p->name }}
                                    </option>
                                @endforeach
                            </select>
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Môn học <span class="text-red-500">*</span></label>
                            <select name="subject_id" required class="w-full text-sm border-gray-300 rounded-md">
                                @foreach($subjects as $subj)
                                    <option value="{{ $subj->id }}" {{ old('subject_id', $session->subject_id) == $subj->id ? 'selected' : '' }}>
                                        [{{ $subj->code }}] {{ $subj->name }}
                                    </option>
                                @endforeach
                            </select>
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Tiêu đề ca thi <span class="text-red-500">*</span></label>
                        <input type="text" name="title" value="{{ old('title', $session->title) }}" required class="w-full text-sm border-gray-300 rounded-md">
                    </div>

                    <div class="p-4 bg-emerald-50 rounded-lg border border-emerald-200">
                        <label class="block text-sm font-bold text-emerald-900 mb-1">
                            Chọn đề thi chính thức (Đã được duyệt) <span class="text-red-500">*</span>
                        </label>
                        <select name="exam_id" required class="w-full text-sm border-emerald-300 rounded-md bg-white">
                            @foreach($approvedExams as $ae)
                                <option value="{{ $ae->id }}" {{ old('exam_id', $session->exam_id) == $ae->id ? 'selected' : '' }}>
                                    [{{ $ae->code }}] {{ $ae->title }} &bull; Môn: {{ $ae->subject->name ?? 'N/A' }}
                                </option>
                            @endforeach
                        </select>
                    </div>

                    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Ngày thi <span class="text-red-500">*</span></label>
                            <input type="date" name="session_date" value="{{ old('session_date', $session->session_date ? \Carbon\Carbon::parse($session->session_date)->toDateString() : '') }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Giờ bắt đầu <span class="text-red-500">*</span></label>
                            <input type="time" name="start_time" value="{{ old('start_time', $session->start_time) }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Giờ kết thúc <span class="text-red-500">*</span></label>
                            <input type="time" name="end_time" value="{{ old('end_time', $session->end_time) }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Thời lượng làm bài (Phút) <span class="text-red-500">*</span></label>
                        <input type="number" name="duration_minutes" value="{{ old('duration_minutes', $session->duration_minutes) }}" min="5" max="300" required class="w-full text-sm border-gray-300 rounded-md">
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-2">Bố trí phòng thi <span class="text-red-500">*</span></label>
                        <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3">
                            @foreach($rooms as $room)
                                <label class="flex items-center p-3 rounded-lg border border-gray-200 bg-gray-50 hover:bg-gray-100 cursor-pointer">
                                    <input type="checkbox" name="rooms[]" value="{{ $room->id }}" {{ in_array($room->id, $selectedRooms) ? 'checked' : '' }} class="h-4 w-4 text-indigo-600 rounded">
                                    <div class="ml-3">
                                        <div class="font-bold text-sm text-gray-800">{{ $room->code }}</div>
                                        <div class="text-xs text-gray-500">{{ $room->name }} ({{ $room->capacity }} máy)</div>
                                    </div>
                                </label>
                            @endforeach
                        </div>
                    </div>

                    <div class="flex justify-end space-x-3 pt-4 border-t border-gray-100">
                        <a href="{{ route('examination.sessions.show', $session->id) }}" class="px-5 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-semibold rounded-md transition">
                            Hủy bỏ
                        </a>
                        <button type="submit" class="px-6 py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Cập nhật ca thi
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</x-app-layout>
