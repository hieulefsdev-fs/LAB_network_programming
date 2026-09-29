<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Chỉnh sửa Kỳ thi') }}
            </h2>
            <a href="{{ route('examination.periods.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Quay lại danh sách
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-2xl mx-auto sm:px-6 lg:px-8">
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6 sm:p-8">
                <form action="{{ route('examination.periods.update', $period->id) }}" method="POST" class="space-y-6">
                    @csrf
                    @method('PUT')

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Tên kỳ thi <span class="text-red-500">*</span></label>
                        <input type="text" name="name" value="{{ old('name', $period->name) }}" required class="w-full text-sm border-gray-300 rounded-md">
                    </div>

                    <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Năm học <span class="text-red-500">*</span></label>
                            <input type="text" name="academic_year" value="{{ old('academic_year', $period->academic_year) }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Học kỳ <span class="text-red-500">*</span></label>
                            <select name="semester" required class="w-full text-sm border-gray-300 rounded-md">
                                <option value="Học kỳ 1" {{ old('semester', $period->semester) == 'Học kỳ 1' ? 'selected' : '' }}>Học kỳ 1</option>
                                <option value="Học kỳ 2" {{ old('semester', $period->semester) == 'Học kỳ 2' ? 'selected' : '' }}>Học kỳ 2</option>
                                <option value="Học kỳ Hè" {{ old('semester', $period->semester) == 'Học kỳ Hè' ? 'selected' : '' }}>Học kỳ Hè</option>
                            </select>
                        </div>
                    </div>

                    <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Ngày bắt đầu <span class="text-red-500">*</span></label>
                            <input type="date" name="start_date" value="{{ old('start_date', $period->start_date ? \Carbon\Carbon::parse($period->start_date)->toDateString() : '') }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Ngày kết thúc <span class="text-red-500">*</span></label>
                            <input type="date" name="end_date" value="{{ old('end_date', $period->end_date ? \Carbon\Carbon::parse($period->end_date)->toDateString() : '') }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Trạng thái <span class="text-red-500">*</span></label>
                            <select name="status" required class="w-full text-sm border-gray-300 rounded-md">
                                <option value="upcoming" {{ old('status', $period->status) == 'upcoming' ? 'selected' : '' }}>Sắp diễn ra</option>
                                <option value="ongoing" {{ old('status', $period->status) == 'ongoing' ? 'selected' : '' }}>Đang diễn ra</option>
                                <option value="completed" {{ old('status', $period->status) == 'completed' ? 'selected' : '' }}>Hoàn thành</option>
                                <option value="closed" {{ old('status', $period->status) == 'closed' ? 'selected' : '' }}>Đã đóng</option>
                            </select>
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Ghi chú / Mô tả</label>
                        <textarea name="description" rows="3" class="w-full text-sm border-gray-300 rounded-md">{{ old('description', $period->description) }}</textarea>
                    </div>

                    <div class="flex justify-end space-x-3 pt-4 border-t border-gray-100">
                        <a href="{{ route('examination.periods.index') }}" class="px-5 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-semibold rounded-md transition">
                            Hủy bỏ
                        </a>
                        <button type="submit" class="px-6 py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Cập nhật kỳ thi
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</x-app-layout>
