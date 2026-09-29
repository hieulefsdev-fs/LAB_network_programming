<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Quản lý & Xử lý Đơn Phúc khảo') }}
            </h2>
            <a href="{{ route('training.dashboard') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Dashboard Đào tạo
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Bộ lọc trạng thái -->
            <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm">
                <form action="{{ route('training.regrades.index') }}" method="GET" class="flex gap-4">
                    <select name="status" class="text-sm border-gray-300 rounded-md">
                        <option value="">-- Tất cả trạng thái --</option>
                        <option value="PENDING" {{ request('status') == 'PENDING' ? 'selected' : '' }}>Chờ xử lý (PENDING)</option>
                        <option value="PROCESSING" {{ request('status') == 'PROCESSING' ? 'selected' : '' }}>Đang thụ lý (PROCESSING)</option>
                        <option value="ACCEPTED" {{ request('status') == 'ACCEPTED' ? 'selected' : '' }}>Chấp nhận (ACCEPTED)</option>
                        <option value="REJECTED" {{ request('status') == 'REJECTED' ? 'selected' : '' }}>Từ chối (REJECTED)</option>
                        <option value="COMPLETED" {{ request('status') == 'COMPLETED' ? 'selected' : '' }}>Hoàn tất (COMPLETED)</option>
                    </select>
                    <button type="submit" class="px-5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-md shadow transition">
                        Lọc đơn
                    </button>
                    <a href="{{ route('training.regrades.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-medium rounded-md transition">
                        Đặt lại
                    </a>
                </form>
            </div>

            <!-- Bảng danh sách đơn phúc khảo -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Sinh viên nộp đơn</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-center font-semibold">Điểm hiện tại</th>
                                <th class="px-6 py-3 text-center font-semibold">Điểm sau phúc khảo</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái</th>
                                <th class="px-6 py-3 text-center font-semibold">Thời gian gửi</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($requests as $rg)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-bold text-gray-900">
                                        <div>{{ $rg->student->name ?? 'Sinh viên' }}</div>
                                        <div class="text-xs text-gray-400 font-mono">{{ $rg->student->code ?: $rg->student->email }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-gray-700 font-medium">
                                        {{ $rg->subject->name ?? 'N/A' }}
                                    </td>
                                    <td class="px-6 py-4 text-center font-bold text-gray-700">
                                        {{ $rg->old_score !== null ? number_format($rg->old_score, 2) : number_format($rg->examAttempt->total_score ?? 0, 2) }}
                                    </td>
                                    <td class="px-6 py-4 text-center font-bold">
                                        @if($rg->new_score !== null)
                                            <span class="text-emerald-700">{{ number_format($rg->new_score, 2) }}</span>
                                        @else
                                            <span class="text-gray-400">--</span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex px-2.5 py-0.5 rounded-full text-xs font-bold
                                            @if($rg->status === 'ACCEPTED' || $rg->status === 'COMPLETED') bg-green-100 text-green-800
                                            @elseif($rg->status === 'REJECTED') bg-red-100 text-red-800
                                            @elseif($rg->status === 'PROCESSING') bg-blue-100 text-blue-800
                                            @else bg-amber-100 text-amber-800 @endif">
                                            {{ $rg->status }}
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-center text-xs text-gray-500 font-mono">
                                        {{ $rg->created_at->format('d/m/Y H:i') }}
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        <a href="{{ route('training.regrades.show', $rg->id) }}" class="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded text-xs font-semibold shadow transition">
                                            Xử lý đơn &rarr;
                                        </a>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="7" class="px-6 py-12 text-center text-gray-400">Không có đơn phúc khảo nào.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>

                @if($requests->hasPages())
                    <div class="p-4 border-t border-gray-200 bg-gray-50">
                        {{ $requests->links() }}
                    </div>
                @endif
            </div>

        </div>
    </div>
</x-app-layout>
