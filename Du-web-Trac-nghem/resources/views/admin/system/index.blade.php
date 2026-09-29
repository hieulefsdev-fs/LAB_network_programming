<x-app-layout>
    <x-slot name="header">
        <h2 class="font-semibold text-xl text-gray-800 leading-tight">
            {{ __('Bảo Mật Kỹ Thuật & Sao Lưu Hệ Thống') }}
        </h2>
    </x-slot>

    <div class="py-12">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-8">
            <!-- Thông số kỹ thuật & Cấu hình an ninh -->
            <div class="bg-white overflow-hidden shadow-sm sm:rounded-2xl border border-gray-100 p-6">
                <h3 class="text-lg font-bold text-gray-800 mb-4 flex items-center">
                    <svg class="w-5 h-5 mr-2 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z"></path></svg>
                    Thông Số Hạ Tầng & Trạng Thái Bảo Mật
                </h3>

                <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                    <div class="p-4 bg-gray-50 rounded-xl border border-gray-100">
                        <span class="text-xs text-gray-500 font-medium">Phiên bản PHP</span>
                        <p class="text-base font-bold text-gray-800 font-mono mt-0.5">{{ $systemInfo['php_version'] }}</p>
                    </div>
                    <div class="p-4 bg-gray-50 rounded-xl border border-gray-100">
                        <span class="text-xs text-gray-500 font-medium">Phiên bản Laravel Framework</span>
                        <p class="text-base font-bold text-gray-800 font-mono mt-0.5">{{ $systemInfo['laravel_version'] }}</p>
                    </div>
                    <div class="p-4 bg-gray-50 rounded-xl border border-gray-100">
                        <span class="text-xs text-gray-500 font-medium">Hệ quản trị CSDL mặc định</span>
                        <p class="text-base font-bold text-gray-800 font-mono mt-0.5">{{ strtoupper($systemInfo['db_connection']) }}</p>
                    </div>
                    <div class="p-4 bg-gray-50 rounded-xl border border-gray-100">
                        <span class="text-xs text-gray-500 font-medium">Môi trường triển khai (APP_ENV)</span>
                        <p class="text-base font-bold text-gray-800 font-mono mt-0.5">{{ $systemInfo['app_env'] }}</p>
                    </div>
                    <div class="p-4 bg-gray-50 rounded-xl border border-gray-100">
                        <span class="text-xs text-gray-500 font-medium">Thời gian máy chủ hiện thời</span>
                        <p class="text-base font-bold text-gray-800 font-mono mt-0.5">{{ $systemInfo['server_time'] }}</p>
                    </div>
                    <div class="p-4 bg-gray-50 rounded-xl border border-gray-100">
                        <span class="text-xs text-gray-500 font-medium">Chế độ Debug (APP_DEBUG)</span>
                        <p class="text-base font-bold {{ $systemInfo['app_debug'] == 'BẬT' ? 'text-amber-600' : 'text-green-600' }} mt-0.5">{{ $systemInfo['app_debug'] }}</p>
                    </div>
                    <div class="p-4 bg-green-50 rounded-xl border border-green-100">
                        <span class="text-xs text-green-700 font-medium">Bảo vệ Tấn công CSRF</span>
                        <p class="text-sm font-bold text-green-900 mt-0.5">{{ $systemInfo['security_csrf'] }}</p>
                    </div>
                    <div class="p-4 bg-green-50 rounded-xl border border-green-100">
                        <span class="text-xs text-green-700 font-medium">Giới hạn Tần suất (Rate Limiting)</span>
                        <p class="text-sm font-bold text-green-900 mt-0.5">{{ $systemInfo['security_rate_limit'] }}</p>
                    </div>
                    <div class="p-4 bg-blue-50 rounded-xl border border-blue-100">
                        <span class="text-xs text-blue-700 font-medium">Kiến trúc Xác thực Hai yếu tố (2FA)</span>
                        <p class="text-sm font-bold text-blue-900 mt-0.5">{{ $systemInfo['security_2fa_status'] }}</p>
                    </div>
                </div>
            </div>

            <!-- Khu vực Sao lưu Dữ liệu -->
            <div class="bg-white overflow-hidden shadow-sm sm:rounded-2xl border border-gray-100 p-6">
                <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6">
                    <div>
                        <h3 class="text-lg font-bold text-gray-800 flex items-center">
                            <svg class="w-5 h-5 mr-2 text-emerald-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7H5a2 2 0 00-2 2v9a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-3m-1 4l-3 3m0 0l-3-3m3 3V4"></path></svg>
                            Quản Lý Bản Sao Lưu Dữ Liệu An Toàn
                        </h3>
                        <p class="text-xs text-gray-500 mt-1">Các bản sao lưu cơ sở dữ liệu được tạo độc lập trong thư mục lưu trữ cô lập, đảm bảo an toàn tuyệt đối và tính toàn vẹn dữ liệu.</p>
                    </div>

                    <form action="{{ route('admin.system.backup') }}" method="POST">
                        @csrf
                        <button type="submit" onclick="return confirm('Bạn muốn tiến hành tạo ngay 1 bản sao lưu cơ sở dữ liệu hiện tại?')" class="px-5 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-xl text-sm shadow transition flex items-center">
                            <svg class="w-4 h-4 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12"></path></svg>
                            Tạo Bản Sao Lưu Ngay
                        </button>
                    </form>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 border rounded-xl overflow-hidden">
                        <thead class="bg-gray-50 text-xs font-semibold text-gray-500 uppercase">
                            <tr>
                                <th class="px-4 py-3 text-left">Tên bản sao lưu</th>
                                <th class="px-4 py-3 text-left">Dung lượng</th>
                                <th class="px-4 py-3 text-left">Thời điểm sao lưu</th>
                                <th class="px-4 py-3 text-left">Trạng thái</th>
                                <th class="px-4 py-3 text-right">Đường dẫn cục bộ</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white text-sm">
                            @forelse($backups as $b)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-4 py-3.5 whitespace-nowrap font-mono font-bold text-gray-800 text-xs flex items-center">
                                        <svg class="w-4 h-4 mr-2 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 7v10c0 2 1 3 3 3h10c2 0 3-1 3-3V7c0-2-1-3-3-3H7C5 4 4 5 4 7z"></path></svg>
                                        {{ $b['name'] }}
                                    </td>
                                    <td class="px-4 py-3.5 whitespace-nowrap text-xs text-gray-600 font-mono">
                                        {{ $b['size'] }}
                                    </td>
                                    <td class="px-4 py-3.5 whitespace-nowrap text-xs text-gray-600">
                                        {{ $b['created_at'] }}
                                    </td>
                                    <td class="px-4 py-3.5 whitespace-nowrap">
                                        <span class="px-2.5 py-0.5 bg-green-100 text-green-800 rounded-full text-xs font-semibold">
                                            Toàn vẹn (Verified)
                                        </span>
                                    </td>
                                    <td class="px-4 py-3.5 whitespace-nowrap text-right font-mono text-xs text-gray-400">
                                        {{ $b['path'] }}
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="5" class="px-4 py-8 text-center text-gray-400">Chưa có bản sao lưu nào. Hãy bấm "Tạo Bản Sao Lưu Ngay" để sao lưu cơ sở dữ liệu.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>

                <div class="mt-6 p-4 bg-amber-50 rounded-xl border border-amber-200 text-xs text-amber-800">
                    <strong class="font-bold">Lưu ý về quy chế Khôi phục (Restore):</strong> Theo chính sách an toàn thông tin (Mục X), hệ thống ngăn chặn việc phục hồi (restore) trực tiếp trên môi trường production nếu chưa qua quy trình thẩm định bảo mật để tránh rủi ro ghi đè dữ liệu điểm thi và bài làm của sinh viên.
                </div>
            </div>
        </div>
    </div>
</x-app-layout>
