<x-app-layout>
    <x-slot name="header">
        <h2 class="font-semibold text-xl text-gray-800 leading-tight">
            {{ __('Nhật Ký Kiểm Toán Hệ Thống (Audit Logs)') }}
        </h2>
    </x-slot>

    <div class="py-12">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">
            <div class="bg-white overflow-hidden shadow-sm sm:rounded-2xl border border-gray-100 p-6">
                <!-- Bộ lọc -->
                <form method="GET" action="{{ route('admin.logs.index') }}" class="flex flex-wrap items-center gap-3 mb-6">
                    <input type="text" name="search" placeholder="Tìm nội dung, IP..." value="{{ request('search') }}" class="border border-gray-300 rounded-xl px-4 py-2 text-sm w-64 focus:ring-indigo-500 focus:border-indigo-500">
                    
                    <select name="action" class="border border-gray-300 rounded-xl px-4 py-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
                        <option value="">-- Tất cả hành động --</option>
                        @foreach($actions as $act)
                            <option value="{{ $act }}" {{ request('action') == $act ? 'selected' : '' }}>{{ $act }}</option>
                        @endforeach
                    </select>

                    <select name="user_id" class="border border-gray-300 rounded-xl px-4 py-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
                        <option value="">-- Tất cả người dùng --</option>
                        @foreach($users as $u)
                            <option value="{{ $u->id }}" {{ request('user_id') == $u->id ? 'selected' : '' }}>{{ $u->name }} ({{ $u->role_name }})</option>
                        @endforeach
                    </select>

                    <button type="submit" class="bg-gray-800 hover:bg-gray-900 text-white px-5 py-2 rounded-xl text-sm font-bold shadow-sm transition">
                        Lọc Nhật Ký
                    </button>
                    @if(request()->anyFilled(['search', 'action', 'user_id']))
                        <a href="{{ route('admin.logs.index') }}" class="text-sm text-gray-500 hover:text-gray-700 underline">Bỏ lọc</a>
                    @endif
                </form>

                <!-- Bảng Logs -->
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 border rounded-xl overflow-hidden">
                        <thead class="bg-gray-50 text-xs font-semibold text-gray-500 uppercase">
                            <tr>
                                <th class="px-4 py-3 text-left">Thời gian</th>
                                <th class="px-4 py-3 text-left">Người thao tác</th>
                                <th class="px-4 py-3 text-left">Hành động</th>
                                <th class="px-4 py-3 text-left">Mô tả chi tiết</th>
                                <th class="px-4 py-3 text-left">Đối tượng (Target)</th>
                                <th class="px-4 py-3 text-right">IP Client</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white text-sm">
                            @forelse($logs as $log)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-4 py-3.5 whitespace-nowrap text-xs text-gray-500 font-mono">
                                        {{ $log->created_at->format('H:i:s d/m/Y') }}
                                    </td>
                                    <td class="px-4 py-3.5 whitespace-nowrap">
                                        @if($log->user)
                                            <div class="font-bold text-gray-900">{{ $log->user->name }}</div>
                                            <span class="text-xs text-indigo-600 font-semibold">{{ $log->user->role_name }}</span>
                                        @else
                                            <span class="text-gray-400 italic">Khách vãng lai / System</span>
                                        @endif
                                    </td>
                                    <td class="px-4 py-3.5 whitespace-nowrap">
                                        <span class="px-2.5 py-1 bg-indigo-50 text-indigo-700 font-mono text-xs rounded-lg font-semibold border border-indigo-100">
                                            {{ $log->action }}
                                        </span>
                                    </td>
                                    <td class="px-4 py-3.5 text-gray-700 max-w-lg">
                                        {{ $log->description }}
                                    </td>
                                    <td class="px-4 py-3.5 whitespace-nowrap font-mono text-xs text-gray-500">
                                        @if($log->loggable_type)
                                            {{ class_basename($log->loggable_type) }} #{{ $log->loggable_id }}
                                        @else
                                            ---
                                        @endif
                                    </td>
                                    <td class="px-4 py-3.5 whitespace-nowrap text-right font-mono text-xs text-gray-500">
                                        {{ $log->ip_address ?: '127.0.0.1' }}
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="6" class="px-4 py-12 text-center text-gray-400">Không có bản ghi nhật ký nào phù hợp bộ lọc.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>

                <div class="mt-4">
                    {{ $logs->links() }}
                </div>
            </div>
        </div>
    </div>
</x-app-layout>
