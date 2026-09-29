<x-app-layout>
    <x-slot name="header">
        <h2 class="font-semibold text-xl text-gray-800 leading-tight">
            {{ __('Quản Lý Tài Khoản & Phân Quyền (8 Roles)') }}
        </h2>
    </x-slot>

    <div class="py-12">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">
            <div class="bg-white overflow-hidden shadow-sm sm:rounded-2xl border border-gray-100 p-6">
                <!-- Bộ lọc & Thao tác nhanh -->
                <div class="flex flex-col lg:flex-row justify-between items-start lg:items-center gap-4 mb-6">
                    <form method="GET" action="{{ route('users.index') }}" class="flex flex-wrap items-center gap-3">
                        <input type="text" name="search" placeholder="Tìm tên, email, MSSV/mã..." value="{{ request('search') }}" class="border border-gray-300 rounded-xl px-4 py-2 text-sm w-64 focus:ring-indigo-500 focus:border-indigo-500">
                        
                        <select name="role" class="border border-gray-300 rounded-xl px-4 py-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
                            <option value="">-- Tất cả 8 vai trò --</option>
                            <option value="admin" {{ request('role') == 'admin' ? 'selected' : '' }}>Admin hệ thống</option>
                            <option value="teacher" {{ request('role') == 'teacher' ? 'selected' : '' }}>Giảng viên</option>
                            <option value="manager" {{ request('role') == 'manager' ? 'selected' : '' }}>Phòng Quản lý</option>
                            <option value="examination" {{ request('role') == 'examination' ? 'selected' : '' }}>Phòng Khảo thí</option>
                            <option value="faculty" {{ request('role') == 'faculty' ? 'selected' : '' }}>Khoa</option>
                            <option value="invigilator" {{ request('role') == 'invigilator' ? 'selected' : '' }}>Giám sát thi</option>
                            <option value="student" {{ request('role') == 'student' ? 'selected' : '' }}>Sinh viên</option>
                            <option value="training" {{ request('role') == 'training' ? 'selected' : '' }}>Phòng Đào tạo</option>
                        </select>

                        <select name="faculty_id" class="border border-gray-300 rounded-xl px-4 py-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
                            <option value="">-- Tất cả Khoa --</option>
                            @foreach($faculties as $f)
                                <option value="{{ $f->id }}" {{ request('faculty_id') == $f->id ? 'selected' : '' }}>{{ $f->name }}</option>
                            @endforeach
                        </select>

                        <select name="status" class="border border-gray-300 rounded-xl px-4 py-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
                            <option value="">-- Trạng thái --</option>
                            <option value="active" {{ request('status') == 'active' ? 'selected' : '' }}>Đang hoạt động</option>
                            <option value="locked" {{ request('status') == 'locked' ? 'selected' : '' }}>Bị khóa</option>
                        </select>

                        <button type="submit" class="bg-gray-800 hover:bg-gray-900 text-white px-5 py-2 rounded-xl text-sm font-bold shadow-sm transition">
                            Lọc
                        </button>
                        @if(request()->anyFilled(['search', 'role', 'faculty_id', 'status']))
                            <a href="{{ route('users.index') }}" class="text-sm text-gray-500 hover:text-gray-700 underline">Bỏ lọc</a>
                        @endif
                    </form>

                    <div class="flex items-center gap-3">
                        <button onclick="document.getElementById('importCsvDiv').classList.toggle('hidden')" class="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-xl text-sm shadow transition flex items-center">
                            <svg class="w-4 h-4 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12"></path></svg>
                            Import CSV
                        </button>
                        <a href="{{ route('users.create') }}" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-bold rounded-xl text-sm shadow transition flex items-center">
                            <svg class="w-4 h-4 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path></svg>
                            Tạo Tài Khoản
                        </a>
                    </div>
                </div>

                <!-- Khu vực Import CSV (Ẩn mặc định) -->
                <div id="importCsvDiv" class="hidden mb-6 p-5 border border-emerald-200 bg-emerald-50 rounded-2xl">
                    <h4 class="font-bold text-emerald-900 mb-1">Import tài khoản hàng loạt từ file CSV</h4>
                    <p class="text-xs text-emerald-700 mb-4">File CSV bao gồm tiêu đề: Cột 0 (Tên), Cột 1 (Email), Cột 2 (Role: student/teacher/...), Cột 3 (Mã/MSSV), Cột 4 (Mật khẩu - Bỏ trống mặc định là password123)</p>
                    <form action="{{ route('users.import') }}" method="POST" enctype="multipart/form-data" class="flex flex-wrap items-center gap-4">
                        @csrf
                        <input type="file" name="file" accept=".csv,text/csv,text/plain" required class="text-sm bg-white p-2 rounded-xl border border-emerald-300">
                        <button type="submit" class="bg-emerald-600 hover:bg-emerald-700 text-white font-bold px-5 py-2 rounded-xl text-sm shadow transition">Tiến hành Import</button>
                    </form>
                </div>

                <!-- Bảng danh sách User -->
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 border rounded-xl overflow-hidden">
                        <thead class="bg-gray-50">
                            <tr>
                                <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Họ và Tên</th>
                                <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Mã / MSSV</th>
                                <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Email</th>
                                <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Khoa</th>
                                <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Vai trò (Role)</th>
                                <th class="px-4 py-3 text-center text-xs font-semibold text-gray-500 uppercase">Trạng thái</th>
                                <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="bg-white divide-y divide-gray-100 text-sm">
                            @forelse($users as $user)
                            <tr class="hover:bg-gray-50">
                                <td class="px-4 py-3.5 whitespace-nowrap font-medium text-gray-900">
                                    {{ $user->name }}
                                    @if($user->phone)
                                        <div class="text-xs text-gray-400">SĐT: {{ $user->phone }}</div>
                                    @endif
                                </td>
                                <td class="px-4 py-3.5 whitespace-nowrap font-mono text-xs text-gray-600 font-bold">
                                    {{ $user->code ?: '---' }}
                                </td>
                                <td class="px-4 py-3.5 whitespace-nowrap text-gray-600 text-xs">
                                    {{ $user->email }}
                                </td>
                                <td class="px-4 py-3.5 whitespace-nowrap text-xs text-gray-600">
                                    {{ $user->faculty->name ?? '---' }}
                                </td>
                                <td class="px-4 py-3.5 whitespace-nowrap">
                                    @php
                                        $roleStyles = [
                                            'admin' => 'bg-red-100 text-red-800 border-red-200',
                                            'teacher' => 'bg-blue-100 text-blue-800 border-blue-200',
                                            'manager' => 'bg-purple-100 text-purple-800 border-purple-200',
                                            'examination' => 'bg-amber-100 text-amber-800 border-amber-200',
                                            'faculty' => 'bg-emerald-100 text-emerald-800 border-emerald-200',
                                            'invigilator' => 'bg-cyan-100 text-cyan-800 border-cyan-200',
                                            'student' => 'bg-green-100 text-green-800 border-green-200',
                                            'training' => 'bg-pink-100 text-pink-800 border-pink-200',
                                        ];
                                    @endphp
                                    <span class="px-2.5 py-1 text-xs font-bold rounded-lg border {{ $roleStyles[$user->role] ?? 'bg-gray-100 text-gray-800' }}">
                                        {{ $user->role_name }}
                                    </span>
                                </td>
                                <td class="px-4 py-3.5 whitespace-nowrap text-center">
                                    @if($user->status == 'active')
                                        <span class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold bg-green-100 text-green-800">
                                            Hoạt động
                                        </span>
                                    @else
                                        <span class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold bg-red-100 text-red-800">
                                            Bị khóa
                                        </span>
                                    @endif
                                </td>
                                <td class="px-4 py-3.5 whitespace-nowrap text-right text-xs space-x-2">
                                    <a href="{{ route('users.edit', $user->id) }}" class="text-indigo-600 hover:text-indigo-900 font-semibold">Sửa</a>
                                    
                                    <span class="text-gray-300">|</span>
                                    <form action="{{ route('users.toggle_status', $user->id) }}" method="POST" class="inline">
                                        @csrf
                                        <button type="submit" class="{{ $user->status == 'active' ? 'text-amber-600 hover:text-amber-800' : 'text-emerald-600 hover:text-emerald-800' }} font-semibold">
                                            {{ $user->status == 'active' ? 'Khóa' : 'Mở' }}
                                        </button>
                                    </form>

                                    <span class="text-gray-300">|</span>
                                    <form action="{{ route('users.reset_password', $user->id) }}" method="POST" class="inline" onsubmit="return confirm('Đặt lại mật khẩu cho tài khoản này về password123?')">
                                        @csrf
                                        <button type="submit" class="text-blue-600 hover:text-blue-800 font-semibold">Reset Pass</button>
                                    </form>

                                    @if($user->id !== auth()->id())
                                        <span class="text-gray-300">|</span>
                                        <form action="{{ route('users.destroy', $user->id) }}" method="POST" class="inline" onsubmit="return confirm('Bạn có chắc chắn muốn xóa vĩnh viễn tài khoản này?');">
                                            @csrf
                                            @method('DELETE')
                                            <button type="submit" class="text-red-600 hover:text-red-800 font-semibold">Xóa</button>
                                        </form>
                                    @endif
                                </td>
                            </tr>
                            @empty
                            <tr>
                                <td colspan="7" class="px-4 py-8 text-center text-gray-500">Không tìm thấy tài khoản nào phù hợp.</td>
                            </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>

                <div class="mt-4">
                    {{ $users->links() }}
                </div>
            </div>
        </div>
    </div>
</x-app-layout>
