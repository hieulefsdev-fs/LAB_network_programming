<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Phòng Quản lý - Kiểm duyệt Đề thi') }}
            </h2>
            <a href="{{ route('manager.approved_exams') }}" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-md shadow transition">
                🗂️ Kho đề đã duyệt
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- 4 Thẻ thống kê -->
            <div class="grid grid-cols-1 md:grid-cols-4 gap-5">
                <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-5 flex items-center justify-between">
                    <div>
                        <p class="text-xs uppercase font-bold text-gray-400">Đề mới gửi đến</p>
                        <p class="text-3xl font-extrabold text-blue-600 mt-1">{{ $stats['new_submitted'] }}</p>
                    </div>
                    <div class="w-12 h-12 rounded-lg bg-blue-50 text-blue-600 flex items-center justify-center font-bold text-xl">
                        📥
                    </div>
                </div>

                <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-5 flex items-center justify-between">
                    <div>
                        <p class="text-xs uppercase font-bold text-gray-400">Đang kiểm tra</p>
                        <p class="text-3xl font-extrabold text-indigo-600 mt-1">{{ $stats['reviewing'] }}</p>
                    </div>
                    <div class="w-12 h-12 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center font-bold text-xl">
                        🔍
                    </div>
                </div>

                <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-5 flex items-center justify-between">
                    <div>
                        <p class="text-xs uppercase font-bold text-gray-400">Yêu cầu sửa</p>
                        <p class="text-3xl font-extrabold text-amber-600 mt-1">{{ $stats['need_revision'] }}</p>
                    </div>
                    <div class="w-12 h-12 rounded-lg bg-amber-50 text-amber-600 flex items-center justify-center font-bold text-xl">
                        ⚠️
                    </div>
                </div>

                <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-5 flex items-center justify-between">
                    <div>
                        <p class="text-xs uppercase font-bold text-gray-400">Đề đã phê duyệt</p>
                        <p class="text-3xl font-extrabold text-green-600 mt-1">{{ $stats['approved'] }}</p>
                    </div>
                    <div class="w-12 h-12 rounded-lg bg-green-50 text-green-600 flex items-center justify-center font-bold text-xl">
                        ✅
                    </div>
                </div>
            </div>

            <!-- Danh sách đề thi đang chờ duyệt -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800">Đề thi cần kiểm tra & phê duyệt</h3>
                    <a href="{{ route('manager.exams.index') }}" class="text-xs font-semibold text-indigo-600 hover:text-indigo-800">
                        Xem tất cả &rarr;
                    </a>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Tên đề thi</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-left font-semibold">Giảng viên</th>
                                <th class="px-6 py-3 text-center font-semibold">Số câu</th>
                                <th class="px-6 py-3 text-center font-semibold">Thời lượng</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái</th>
                                <th class="px-6 py-3 text-right font-semibold">Hành động</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($pendingExams as $exam)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-bold text-gray-900">
                                        <div>{{ $exam->title }}</div>
                                        <div class="text-xs text-gray-400 font-mono">Mã: {{ $exam->code ?: 'DE-' . $exam->id }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-gray-600 font-medium">
                                        {{ $exam->subject->name ?? 'N/A' }}
                                    </td>
                                    <td class="px-6 py-4 text-gray-700">
                                        {{ $exam->creator->name ?? 'N/A' }}
                                    </td>
                                    <td class="px-6 py-4 text-center font-bold text-gray-700">
                                        {{ $exam->questions->count() }} câu
                                    </td>
                                    <td class="px-6 py-4 text-center text-gray-600">
                                        {{ $exam->duration_minutes }} phút
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @if($exam->status === 'SUBMITTED')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-blue-100 text-blue-800">Mới gửi</span>
                                        @elseif($exam->status === 'REVIEWING')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-indigo-100 text-indigo-800">Đang kiểm tra</span>
                                        @else
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-gray-100 text-gray-800">{{ $exam->status }}</span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        <a href="{{ route('manager.exams.show', $exam->id) }}" class="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded text-xs font-semibold shadow transition">
                                            Kiểm tra & Duyệt đề &rarr;
                                        </a>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="7" class="px-6 py-8 text-center text-gray-400">Hiện tại không có đề thi nào đang chờ kiểm duyệt.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
