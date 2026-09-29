<x-app-layout>
    <x-slot name="header">
        <h2 class="font-semibold text-xl text-gray-800 leading-tight">
            Quản lý Ngành Học (Majors)
        </h2>
    </x-slot>

    <div class="py-12">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8">
            <!-- Form Thêm Ngành -->
            <div class="bg-white overflow-hidden shadow-sm sm:rounded-lg mb-6">
                <div class="p-6 text-gray-900 border-b border-gray-200 bg-gray-50">
                    <h3 class="text-lg font-bold mb-4">Thêm Ngành Mới</h3>
                    <form action="{{ route('majors.store') }}" method="POST" class="flex gap-4">
                        @csrf
                        <select name="faculty_id" class="border rounded px-4 py-2 w-1/4" required>
                            <option value="">-- Chọn Khoa --</option>
                            @foreach($faculties as $fac)
                                <option value="{{ $fac->id }}">{{ $fac->name }}</option>
                            @endforeach
                        </select>
                        <input type="text" name="code" placeholder="Mã Ngành (VD: SE)" class="border rounded px-4 py-2 w-1/4" required>
                        <input type="text" name="name" placeholder="Tên Ngành (VD: Kỹ thuật phần mềm)" class="border rounded px-4 py-2 w-2/4" required>
                        <button type="submit" class="bg-indigo-600 hover:bg-indigo-700 text-white font-bold py-2 px-6 rounded">Thêm</button>
                    </form>
                </div>
            </div>

            <!-- Danh sách Ngành -->
            <div class="bg-white overflow-hidden shadow-sm sm:rounded-lg">
                <div class="p-6 text-gray-900">
                    <table class="min-w-full divide-y divide-gray-200 border">
                        <thead class="bg-gray-50">
                            <tr>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Mã Ngành</th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Tên Ngành</th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Thuộc Khoa</th>
                                <th class="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Hành động</th>
                            </tr>
                        </thead>
                        <tbody class="bg-white divide-y divide-gray-200">
                            @foreach($majors as $major)
                            <tr>
                                <td class="px-6 py-4 whitespace-nowrap font-bold text-gray-700">{{ $major->code }}</td>
                                <td class="px-6 py-4 whitespace-nowrap">{{ $major->name }}</td>
                                <td class="px-6 py-4 whitespace-nowrap">{{ $major->faculty->name ?? 'N/A' }}</td>
                                <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                                    <form action="{{ route('majors.destroy', $major->id) }}" method="POST" onsubmit="return confirm('Bạn có chắc muốn xóa ngành này?');">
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
