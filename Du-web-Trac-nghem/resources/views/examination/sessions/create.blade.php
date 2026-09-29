<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Lên lịch Ca thi mới') }}
            </h2>
            <a href="{{ route('examination.sessions.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Quay lại danh sách
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-4xl mx-auto sm:px-6 lg:px-8">
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6 sm:p-8">
                <form action="{{ route('examination.sessions.store') }}" method="POST" class="space-y-6">
                    @csrf

                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Kỳ thi trực thuộc <span class="text-red-500">*</span></label>
                            <select name="examination_period_id" required class="w-full text-sm border-gray-300 rounded-md">
                                <option value="">-- Chọn kỳ thi --</option>
                                @foreach($periods as $p)
                                    <option value="{{ $p->id }}" {{ old('examination_period_id') == $p->id ? 'selected' : '' }}>
                                        {{ $p->name }} ({{ $p->academic_year }})
                                    </option>
                                @endforeach
                            </select>
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Môn học <span class="text-red-500">*</span></label>
                            <select name="subject_id" id="subjectSelect" required class="w-full text-sm border-gray-300 rounded-md">
                                <option value="">-- Chọn môn học --</option>
                                @foreach($subjects as $subj)
                                    <option value="{{ $subj->id }}" {{ old('subject_id') == $subj->id ? 'selected' : '' }}>
                                        [{{ $subj->code }}] {{ $subj->name }}
                                    </option>
                                @endforeach
                            </select>
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Tiêu đề ca thi <span class="text-red-500">*</span></label>
                        <input type="text" name="title" value="{{ old('title') }}" required placeholder="Ví dụ: Ca 1 - Thi môn Kiến trúc công trình" class="w-full text-sm border-gray-300 rounded-md">
                    </div>

                    <!-- Gắn đề thi đã được duyệt -->
                    <div class="p-4 bg-emerald-50 rounded-lg border border-emerald-200">
                        <label class="block text-sm font-bold text-emerald-900 mb-1">
                            Chọn đề thi chính thức <span class="text-red-500">*</span>
                            <span class="text-xs font-normal text-emerald-700 block">
                                🔒 Theo quy chế, hệ thống CHỈ cho phép chọn các đề thi đã được Phòng Quản lý phê duyệt (APPROVED).
                            </span>
                        </label>
                        <select name="exam_id" required class="w-full text-sm border-emerald-300 rounded-md bg-white">
                            <option value="">-- Chọn đề thi đã duyệt --</option>
                            @forelse($approvedExams as $ae)
                                <option value="{{ $ae->id }}" data-subject="{{ $ae->subject_id }}" {{ old('exam_id') == $ae->id ? 'selected' : '' }}>
                                    [{{ $ae->code }}] {{ $ae->title }} &bull; Môn: {{ $ae->subject->name ?? 'N/A' }} ({{ $ae->questions->count() }} câu - {{ $ae->duration_minutes }} phút)
                                </option>
                            @empty
                                <option value="" disabled>Hiện chưa có đề thi nào được duyệt chính thức!</option>
                            @endforelse
                        </select>
                    </div>

                    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Ngày thi <span class="text-red-500">*</span></label>
                            <input type="date" name="session_date" value="{{ old('session_date') }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Giờ bắt đầu <span class="text-red-500">*</span></label>
                            <input type="time" name="start_time" value="{{ old('start_time', '08:00') }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Giờ kết thúc <span class="text-red-500">*</span></label>
                            <input type="time" name="end_time" value="{{ old('end_time', '09:30') }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Thời lượng làm bài thực tế (Phút) <span class="text-red-500">*</span></label>
                        <input type="number" name="duration_minutes" value="{{ old('duration_minutes', 60) }}" min="5" max="300" required class="w-full text-sm border-gray-300 rounded-md">
                    </div>

                    <!-- Bố trí phòng thi -->
                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-2">Bố trí phòng thi cho ca thi <span class="text-red-500">*</span></label>
                        <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3">
                            @foreach($rooms as $room)
                                <label class="flex items-center p-3 rounded-lg border border-gray-200 bg-gray-50 hover:bg-gray-100 cursor-pointer transition">
                                    <input type="checkbox" name="rooms[]" value="{{ $room->id }}" class="h-4 w-4 text-indigo-600 rounded border-gray-300">
                                    <div class="ml-3">
                                        <div class="font-bold text-sm text-gray-800">{{ $room->code }}</div>
                                        <div class="text-xs text-gray-500">{{ $room->name }} (Sức chứa: {{ $room->capacity }} máy)</div>
                                    </div>
                                </label>
                            @endforeach
                        </div>
                    </div>

                    <div class="flex justify-end space-x-3 pt-4 border-t border-gray-100">
                        <a href="{{ route('examination.sessions.index') }}" class="px-5 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-semibold rounded-md transition">
                            Hủy bỏ
                        </a>
                        <button type="submit" class="px-6 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Lưu ca thi & Tiếp tục xếp thí sinh &rarr;
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</x-app-layout>
