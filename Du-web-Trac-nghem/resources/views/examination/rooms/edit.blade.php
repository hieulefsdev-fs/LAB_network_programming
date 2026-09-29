<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Chỉnh sửa Phòng thi: ' . $room->code) }}
            </h2>
            <a href="{{ route('examination.rooms.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Quay lại danh sách
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-2xl mx-auto sm:px-6 lg:px-8">
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6 sm:p-8">
                <form action="{{ route('examination.rooms.update', $room->id) }}" method="POST" class="space-y-6">
                    @csrf
                    @method('PUT')

                    <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Mã phòng thi <span class="text-red-500">*</span></label>
                            <input type="text" name="code" value="{{ old('code', $room->code) }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Tên phòng thi <span class="text-red-500">*</span></label>
                            <input type="text" name="name" value="{{ old('name', $room->name) }}" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>
                    </div>

                    <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Sức chứa tối đa (Máy/Chỗ) <span class="text-red-500">*</span></label>
                            <input type="number" name="capacity" value="{{ old('capacity', $room->capacity) }}" min="1" max="500" required class="w-full text-sm border-gray-300 rounded-md">
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Trạng thái phòng <span class="text-red-500">*</span></label>
                            <select name="status" required class="w-full text-sm border-gray-300 rounded-md">
                                <option value="available" {{ old('status', $room->status) == 'available' ? 'selected' : '' }}>Sẵn sàng (Hoạt động tốt)</option>
                                <option value="maintenance" {{ old('status', $room->status) == 'maintenance' ? 'selected' : '' }}>Bảo trì kỹ thuật</option>
                                <option value="busy" {{ old('status', $room->status) == 'busy' ? 'selected' : '' }}>Đang bận sự kiện khác</option>
                            </select>
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Vị trí / Tòa nhà</label>
                        <input type="text" name="location" value="{{ old('location', $room->location) }}" class="w-full text-sm border-gray-300 rounded-md">
                    </div>

                    <div class="flex justify-end space-x-3 pt-4 border-t border-gray-100">
                        <a href="{{ route('examination.rooms.index') }}" class="px-5 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-semibold rounded-md transition">
                            Hủy bỏ
                        </a>
                        <button type="submit" class="px-6 py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Cập nhật phòng thi
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</x-app-layout>
