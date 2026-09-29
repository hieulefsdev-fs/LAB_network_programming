<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Quản lý Phòng thi & Sức chứa') }}
            </h2>
            <a href="{{ route('examination.rooms.create') }}" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-md shadow transition">
                + Thêm phòng thi mới
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8">
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Mã phòng</th>
                                <th class="px-6 py-3 text-left font-semibold">Tên phòng thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Sức chứa tối đa</th>
                                <th class="px-6 py-3 text-left font-semibold">Vị trí / Tòa nhà</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($rooms as $room)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-mono font-bold text-indigo-700">{{ $room->code }}</td>
                                    <td class="px-6 py-4 font-bold text-gray-900">{{ $room->name }}</td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-bold bg-purple-100 text-purple-800">
                                            {{ $room->capacity }} máy / chỗ
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-gray-600">{{ $room->location ?: 'Chưa cập nhật' }}</td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold
                                            @if($room->status === 'available') bg-green-100 text-green-800
                                            @elseif($room->status === 'busy') bg-yellow-100 text-yellow-800
                                            @else bg-red-100 text-red-800 @endif">
                                            {{ $room->status === 'available' ? 'Sẵn sàng' : ($room->status === 'busy' ? 'Đang bận' : 'Bảo trì') }}
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-right space-x-2">
                                        <a href="{{ route('examination.rooms.edit', $room->id) }}" class="text-xs font-semibold text-blue-600 hover:text-blue-800">Sửa</a>
                                        <form action="{{ route('examination.rooms.destroy', $room->id) }}" method="POST" class="inline" onsubmit="return confirm('Xóa phòng thi này?');">
                                            @csrf
                                            @method('DELETE')
                                            <button type="submit" class="text-xs font-semibold text-red-600 hover:text-red-800">Xóa</button>
                                        </form>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="6" class="px-6 py-12 text-center text-gray-400">Chưa có phòng thi nào trong hệ thống.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>

                @if($rooms->hasPages())
                    <div class="p-4 border-t border-gray-200 bg-gray-50">
                        {{ $rooms->links() }}
                    </div>
                @endif
            </div>
        </div>
    </div>
</x-app-layout>
