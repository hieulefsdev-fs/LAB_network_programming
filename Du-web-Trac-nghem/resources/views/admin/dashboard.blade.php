<x-app-layout>
    <x-slot name="header">
        <h2 class="font-semibold text-xl text-gray-800 leading-tight">
            {{ __('Quản Trị Kỹ Thuật Hệ Thống (Admin)') }}
        </h2>
    </x-slot>

    <div class="py-12">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-8">
            <!-- Alert Banner: Nguyên tắc phân quyền -->
            <div class="bg-indigo-50 border-l-4 border-indigo-500 p-4 rounded-r-xl shadow-sm">
                <div class="flex items-center">
                    <svg class="w-6 h-6 text-indigo-600 mr-3 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
                    <p class="text-sm text-indigo-900 leading-relaxed">
                        <strong class="font-bold">Nguyên tắc phân quyền hệ thống:</strong> Quản trị viên (Admin) chỉ phụ trách kỹ thuật, quản lý tài khoản 8 nhóm đối tượng, cơ cấu tổ chức, bảo mật và nhật ký kiểm toán hệ thống. Các nghiệp vụ tổ chức kỳ thi, lịch thi, phòng thi và ca thi được giao quyền độc lập cho <strong>Phòng Khảo thí</strong>.
                    </p>
                </div>
            </div>

            <!-- Thống kê 8 Roles trong hệ thống -->
            <div>
                <h3 class="text-lg font-bold text-gray-800 mb-4 flex items-center">
                    <svg class="w-5 h-5 mr-2 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z"></path></svg>
                    Phân Bổ Người Dùng Theo 8 Nhóm Đối Tượng
                </h3>
                <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
                    <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 border-l-4 border-blue-500">
                        <p class="text-xs font-semibold text-gray-500 uppercase">1. Giảng viên</p>
                        <p class="text-3xl font-black text-gray-800 mt-1">{{ $roleCounts['teacher'] }}</p>
                        <p class="text-xs text-gray-400 mt-1">Ngân hàng câu hỏi & ra đề</p>
                    </div>
                    <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 border-l-4 border-purple-500">
                        <p class="text-xs font-semibold text-gray-500 uppercase">2. Phòng Quản lý</p>
                        <p class="text-3xl font-black text-gray-800 mt-1">{{ $roleCounts['manager'] }}</p>
                        <p class="text-xs text-gray-400 mt-1">Biên soạn, chuẩn hóa & duyệt đề</p>
                    </div>
                    <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 border-l-4 border-amber-500">
                        <p class="text-xs font-semibold text-gray-500 uppercase">3. Phòng Khảo thí</p>
                        <p class="text-3xl font-black text-gray-800 mt-1">{{ $roleCounts['examination'] }}</p>
                        <p class="text-xs text-gray-400 mt-1">Kỳ thi, ca thi & xếp phòng thi</p>
                    </div>
                    <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 border-l-4 border-emerald-500">
                        <p class="text-xs font-semibold text-gray-500 uppercase">4. Khoa</p>
                        <p class="text-3xl font-black text-gray-800 mt-1">{{ $roleCounts['faculty'] }}</p>
                        <p class="text-xs text-gray-400 mt-1">Phân công coi thi & quản lý GV</p>
                    </div>
                    <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 border-l-4 border-cyan-500">
                        <p class="text-xs font-semibold text-gray-500 uppercase">5. Giám sát thi</p>
                        <p class="text-3xl font-black text-gray-800 mt-1">{{ $roleCounts['invigilator'] }}</p>
                        <p class="text-xs text-gray-400 mt-1">Check-in, giám sát & lập biên bản</p>
                    </div>
                    <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 border-l-4 border-green-500">
                        <p class="text-xs font-semibold text-gray-500 uppercase">6. Sinh viên / Học viên</p>
                        <p class="text-3xl font-black text-gray-800 mt-1">{{ $roleCounts['student'] }}</p>
                        <p class="text-xs text-gray-400 mt-1">Làm bài online, nộp & phúc khảo</p>
                    </div>
                    <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 border-l-4 border-pink-500">
                        <p class="text-xs font-semibold text-gray-500 uppercase">7. Phòng Đào tạo</p>
                        <p class="text-3xl font-black text-gray-800 mt-1">{{ $roleCounts['training'] }}</p>
                        <p class="text-xs text-gray-400 mt-1">Chấm, công bố điểm & phúc khảo</p>
                    </div>
                    <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 border-l-4 border-red-500">
                        <p class="text-xs font-semibold text-gray-500 uppercase">8. Admin hệ thống</p>
                        <p class="text-3xl font-black text-gray-800 mt-1">{{ $roleCounts['admin'] }}</p>
                        <p class="text-xs text-gray-400 mt-1">Quản trị kỹ thuật & kiểm toán</p>
                    </div>
                </div>
            </div>

            <!-- Tổng quan hạ tầng & Cơ cấu tổ chức -->
            <div class="grid grid-cols-2 md:grid-cols-5 gap-4">
                <div class="bg-white p-4 rounded-xl border border-gray-100 shadow-sm text-center">
                    <p class="text-xs text-gray-500 uppercase font-medium">Tổng người dùng</p>
                    <p class="text-2xl font-bold text-gray-800 mt-1">{{ $stats['total_users'] }}</p>
                </div>
                <div class="bg-white p-4 rounded-xl border border-gray-100 shadow-sm text-center">
                    <p class="text-xs text-gray-500 uppercase font-medium">Khoa / Bộ môn</p>
                    <p class="text-2xl font-bold text-gray-800 mt-1">{{ $stats['total_faculties'] }}</p>
                </div>
                <div class="bg-white p-4 rounded-xl border border-gray-100 shadow-sm text-center">
                    <p class="text-xs text-gray-500 uppercase font-medium">Chuyên ngành</p>
                    <p class="text-2xl font-bold text-gray-800 mt-1">{{ $stats['total_majors'] }}</p>
                </div>
                <div class="bg-white p-4 rounded-xl border border-gray-100 shadow-sm text-center">
                    <p class="text-xs text-gray-500 uppercase font-medium">Học phần / Môn học</p>
                    <p class="text-2xl font-bold text-gray-800 mt-1">{{ $stats['total_subjects'] }}</p>
                </div>
                <div class="bg-white p-4 rounded-xl border border-gray-100 shadow-sm text-center">
                    <p class="text-xs text-gray-500 uppercase font-medium">Phòng thi quy chuẩn</p>
                    <p class="text-2xl font-bold text-gray-800 mt-1">{{ $stats['total_rooms'] }}</p>
                </div>
            </div>

            <!-- Các Module Quản trị Kỹ thuật Cốt lõi -->
            <div class="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
                <h3 class="text-lg font-bold text-gray-800 mb-6 flex items-center">
                    <svg class="w-5 h-5 mr-2 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"></path><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path></svg>
                    Công Cụ Quản Trị Hệ Thống
                </h3>
                <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                    <!-- Quản lý Người dùng -->
                    <a href="{{ route('users.index') }}" class="group p-5 bg-gradient-to-br from-blue-50 to-indigo-50/50 rounded-2xl border border-blue-100 hover:shadow-md transition">
                        <div class="w-12 h-12 rounded-xl bg-blue-600 text-white flex items-center justify-center mb-4 group-hover:scale-105 transition">
                            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"></path></svg>
                        </div>
                        <h4 class="font-bold text-gray-900 group-hover:text-blue-600 transition">Quản Lý Người Dùng</h4>
                        <p class="text-xs text-gray-600 mt-2">Thêm, sửa, khóa/mở, reset password và gán role cho 8 nhóm đối tượng.</p>
                    </a>

                    <!-- Cơ cấu tổ chức -->
                    <a href="{{ route('faculties.index') }}" class="group p-5 bg-gradient-to-br from-purple-50 to-pink-50/50 rounded-2xl border border-purple-100 hover:shadow-md transition">
                        <div class="w-12 h-12 rounded-xl bg-purple-600 text-white flex items-center justify-center mb-4 group-hover:scale-105 transition">
                            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"></path></svg>
                        </div>
                        <h4 class="font-bold text-gray-900 group-hover:text-purple-600 transition">Cơ Cấu Tổ Chức</h4>
                        <p class="text-xs text-gray-600 mt-2">Quản lý danh mục Khoa, Ngành học, Môn học và danh mục Phòng thi.</p>
                    </a>

                    <!-- Nhật ký hệ thống -->
                    <a href="{{ route('admin.logs.index') }}" class="group p-5 bg-gradient-to-br from-amber-50 to-orange-50/50 rounded-2xl border border-amber-100 hover:shadow-md transition">
                        <div class="w-12 h-12 rounded-xl bg-amber-600 text-white flex items-center justify-center mb-4 group-hover:scale-105 transition">
                            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-3 7h3m-3 4h3m-6-4h.01M9 16h.01"></path></svg>
                        </div>
                        <h4 class="font-bold text-gray-900 group-hover:text-amber-600 transition">Nhật Ký Kiểm Toán (Logs)</h4>
                        <p class="text-xs text-gray-600 mt-2">Theo dõi toàn bộ vết thao tác: đăng nhập, duyệt đề, tạo kỳ thi, nộp bài, công bố điểm.</p>
                    </a>

                    <!-- Bảo mật & Sao lưu -->
                    <a href="{{ route('admin.system.index') }}" class="group p-5 bg-gradient-to-br from-emerald-50 to-teal-50/50 rounded-2xl border border-emerald-100 hover:shadow-md transition">
                        <div class="w-12 h-12 rounded-xl bg-emerald-600 text-white flex items-center justify-center mb-4 group-hover:scale-105 transition">
                            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7H5a2 2 0 00-2 2v9a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-3m-1 4l-3 3m0 0l-3-3m3 3V4"></path></svg>
                        </div>
                        <h4 class="font-bold text-gray-900 group-hover:text-emerald-600 transition">Bảo Mật & Sao Lưu</h4>
                        <p class="text-xs text-gray-600 mt-2">Thông số hệ thống, cấu hình an ninh CSRF/Throttle, và quản lý các bản sao lưu an toàn.</p>
                    </a>
                </div>
            </div>

            <!-- Nhật ký thao tác gần đây -->
            <div class="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
                <div class="flex items-center justify-between mb-4">
                    <h3 class="text-lg font-bold text-gray-800 flex items-center">
                        <svg class="w-5 h-5 mr-2 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
                        Nhật Ký Thao Tác Hệ Thống Gần Đây
                    </h3>
                    <a href="{{ route('admin.logs.index') }}" class="text-sm font-semibold text-indigo-600 hover:text-indigo-800">
                        Xem tất cả log →
                    </a>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50">
                            <tr>
                                <th class="px-4 py-3 text-left font-medium text-gray-500">Thời gian</th>
                                <th class="px-4 py-3 text-left font-medium text-gray-500">Người thực hiện</th>
                                <th class="px-4 py-3 text-left font-medium text-gray-500">Hành động</th>
                                <th class="px-4 py-3 text-left font-medium text-gray-500">Nội dung / Mô tả</th>
                                <th class="px-4 py-3 text-right font-medium text-gray-500">IP</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($recentLogs as $log)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-4 py-3 whitespace-nowrap text-gray-500 text-xs">
                                        {{ $log->created_at->format('H:i:s d/m/Y') }}
                                    </td>
                                    <td class="px-4 py-3 whitespace-nowrap font-medium text-gray-900">
                                        @if($log->user)
                                            <div>{{ $log->user->name }}</div>
                                            <span class="text-xs text-indigo-600 font-semibold">{{ $log->user->role_name }}</span>
                                        @else
                                            <span class="text-gray-400">Khách / Hệ thống</span>
                                        @endif
                                    </td>
                                    <td class="px-4 py-3 whitespace-nowrap">
                                        <span class="px-2.5 py-1 bg-gray-100 text-gray-700 font-mono text-xs rounded-full">
                                            {{ $log->action }}
                                        </span>
                                    </td>
                                    <td class="px-4 py-3 text-gray-700 max-w-md truncate">
                                        {{ $log->description }}
                                    </td>
                                    <td class="px-4 py-3 text-right font-mono text-xs text-gray-500">
                                        {{ $log->ip_address ?: '127.0.0.1' }}
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="5" class="px-4 py-8 text-center text-gray-400">Chưa có nhật ký hoạt động nào được ghi lại.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</x-app-layout>
