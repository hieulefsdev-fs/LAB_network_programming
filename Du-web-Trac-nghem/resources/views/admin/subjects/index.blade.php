<x-app-layout>
    <x-slot name="header">
        <h2 class="font-semibold text-xl text-gray-800 leading-tight">
            Quản lý Môn Học (Subjects)
        </h2>
    </x-slot>

    <div class="py-12">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8">
            <!-- Form Thêm Môn học -->
            <div class="bg-white overflow-hidden shadow-sm sm:rounded-lg mb-6">
                <div class="p-6 text-gray-900 border-b border-gray-200 bg-gray-50">
                    <h3 class="text-lg font-bold mb-4">Thêm Môn Học Mới</h3>
                    <form action="{{ route('subjects.store') }}" method="POST" class="flex gap-4 items-center">
                        @csrf
                        <select name="major_id" class="border rounded px-4 py-2 w-1/4" required>
                            <option value="">-- Chọn Ngành --</option>
                            @foreach($majors as $maj)
                                <option value="{{ $maj->id }}">{{ $maj->name }} ({{ $maj->faculty->name ?? '' }})</option>
                            @endforeach
                        </select>
                        <input type="text" name="code" placeholder="Mã Môn (VD: INT1001)" class="border rounded px-4 py-2 w-1/5" required>
                        <input type="text" name="name" placeholder="Tên Môn (VD: Lập trình Web)" class="border rounded px-4 py-2 w-2/5" required>
                        <input type="number" name="credits" placeholder="Số tín chỉ" value="3" class="border rounded px-4 py-2 w-24" required min="1">
                        <button type="submit" class="bg-indigo-600 hover:bg-indigo-700 text-white font-bold py-2 px-6 rounded">Thêm</button>
                    </form>
                </div>
            </div>

            <!-- Danh sách Môn học -->
            <div class="bg-white overflow-hidden shadow-sm sm:rounded-lg">
                <div class="p-6 text-gray-900">
                    <table class="min-w-full divide-y divide-gray-200 border">
                        <thead class="bg-gray-50">
                            <tr>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Mã Môn</th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Tên Môn</th>
                                <th class="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Tín chỉ</th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Thuộc Ngành</th>
                                <th class="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Hành động</th>
                            </tr>
                        </thead>
                        <tbody class="bg-white divide-y divide-gray-200">
                            @foreach($subjects as $subject)
                            <tr>
                                <td class="px-6 py-4 whitespace-nowrap font-bold text-gray-700">{{ $subject->code }}</td>
                                <td class="px-6 py-4 whitespace-nowrap">{{ $subject->name }}</td>
                                <td class="px-6 py-4 whitespace-nowrap text-center">{{ $subject->credits }}</td>
                                <td class="px-6 py-4 whitespace-nowrap">{{ $subject->major->name ?? 'N/A' }}</td>
                                <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                                    <form action="{{ route('subjects.destroy', $subject->id) }}" method="POST" onsubmit="return confirm('Bạn có chắc muốn xóa môn này?');">
                                        @csrf @method('DELETE')
                                        <button type="submit" class="text-red-600 hover:text-red-900 font-bold">Xóa</button>
                                    </form>
                                </td>
                            </tr>
                            @endforeach
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</x-app-layout>
