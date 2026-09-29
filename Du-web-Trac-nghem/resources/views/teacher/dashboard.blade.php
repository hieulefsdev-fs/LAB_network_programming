<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Bàn làm việc Giảng viên') }}
            </h2>
            <div class="flex space-x-3">
                <a href="{{ route('questions.create') }}" class="inline-flex items-center px-4 py-2 bg-emerald-600 border border-transparent rounded-md font-semibold text-xs text-white uppercase tracking-widest hover:bg-emerald-700 shadow transition">
                    + Thêm câu hỏi
                </a>
                <a href="{{ route('exams.create') }}" class="inline-flex items-center px-4 py-2 bg-indigo-600 border border-transparent rounded-md font-semibold text-xs text-white uppercase tracking-widest hover:bg-indigo-700 shadow transition">
                    + Soạn đề thi mới
                </a>
            </div>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Cảnh báo đề bị yêu cầu chỉnh sửa -->
            @if(count($revisionAlerts) > 0)
                <div class="bg-amber-50 border-l-4 border-amber-500 p-4 rounded-r-lg shadow-sm">
                    <div class="flex items-start">
                        <div class="flex-shrink-0">
                            <svg class="h-6 w-6 text-amber-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"/></svg>
                        </div>
                        <div class="ml-3">
                            <h3 class="text-sm font-bold text-amber-800">
                                Bạn có {{ count($revisionAlerts) }} đề thi được Phòng Quản lý yêu cầu chỉnh sửa:
                            </h3>
                            <div class="mt-2 text-sm text-amber-700 space-y-1">
                                @foreach($revisionAlerts as $alertExam)
                                    <div class="flex items-center justify-between py-1 border-b border-amber-200 last:border-none">
                                        <span><strong>{{ $alertExam->title }}</strong> ({{ $alertExam->subject->name ?? '' }}): <em>"{{ $alertExam->review_feedback }}"</em></span>
                                        <a href="{{ route('exams.revise', $alertExam->id) }}" class="ml-4 px-2 py-1 bg-amber-600 text-white text-xs font-semibold rounded hover:bg-amber-700">
                                            Xem & Sửa đề &rarr;
                                        </a>
                                    </div>
                                @endforeach
                            </div>
                        </div>
                    </div>
                </div>
            @endif

            <!-- 4 Thẻ thống kê số liệu thật từ Database -->
            <div class="grid grid-cols-1 md:grid-cols-4 gap-5">
                <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-5 flex items-center justify-between">
                    <div>
                        <p class="text-xs uppercase font-bold text-gray-400">Tổng câu hỏi đã tạo</p>
                        <p class="text-3xl font-extrabold text-gray-800 mt-1">{{ $stats['total_questions'] }}</p>
                    </div>
                    <div class="w-12 h-12 rounded-lg bg-emerald-50 text-emerald-600 flex items-center justify-center font-bold text-xl">
                        📚
                    </div>
                </div>

                <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-5 flex items-center justify-between">
                    <div>
                        <p class="text-xs uppercase font-bold text-gray-400">Tổng đề thi đã soạn</p>
                        <p class="text-3xl font-extrabold text-gray-800 mt-1">{{ $stats['total_exams'] }}</p>
                    </div>
                    <div class="w-12 h-12 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center font-bold text-xl">
                        📝
                    </div>
                </div>

                <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-5 flex items-center justify-between">
                    <div>
                        <p class="text-xs uppercase font-bold text-gray-400">Đề đang chờ duyệt</p>
                        <p class="text-3xl font-extrabold text-blue-600 mt-1">{{ $stats['pending_exams'] }}</p>
                    </div>
                    <div class="w-12 h-12 rounded-lg bg-blue-50 text-blue-600 flex items-center justify-center font-bold text-xl">
                        ⏳
                    </div>
                </div>

                <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-5 flex items-center justify-between">
                    <div>
                        <p class="text-xs uppercase font-bold text-gray-400">Đề thi đã duyệt</p>
                        <p class="text-3xl font-extrabold text-green-600 mt-1">{{ $stats['approved_exams'] }}</p>
                    </div>
                    <div class="w-12 h-12 rounded-lg bg-green-50 text-green-600 flex items-center justify-center font-bold text-xl">
                        ✅
                    </div>
                </div>
            </div>

            <!-- Danh sách đề thi gần đây -->
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center">
                    <h3 class="font-bold text-base text-gray-800">Đề thi gần đây của bạn</h3>
                    <a href="{{ route('exams.index') }}" class="text-xs font-semibold text-indigo-600 hover:text-indigo-800">Xem tất cả đề thi &rarr;</a>
                </div>
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Mã đề / Tên đề</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-center font-semibold">Số câu</th>
                                <th class="px-6 py-3 text-center font-semibold">Thời lượng</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($recentExams as $exam)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-medium text-gray-900">
                                        <div class="font-bold">{{ $exam->title }}</div>
                                        <div class="text-xs text-gray-400 font-mono">{{ $exam->code ?: 'Chưa có mã' }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-gray-600">{{ $exam->subject->name ?? 'N/A' }}</td>
                                    <td class="px-6 py-4 text-center font-bold text-gray-700">{{ $exam->questions->count() }}</td>
                                    <td class="px-6 py-4 text-center text-gray-600">{{ $exam->duration_minutes }} phút</td>
                                    <td class="px-6 py-4 text-center">
                                        @if($exam->status === 'APPROVED')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-green-100 text-green-800">Đã duyệt</span>
                                        @elseif($exam->status === 'NEED_REVISION')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-amber-100 text-amber-800">Yêu cầu sửa</span>
                                        @elseif($exam->status === 'SUBMITTED' || $exam->status === 'REVIEWING')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-blue-100 text-blue-800">Đang chờ duyệt</span>
                                        @else
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-gray-100 text-gray-800">Bản nháp</span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-right space-x-2">
                                        <a href="{{ route('exams.show', $exam->id) }}" class="text-indigo-600 hover:text-indigo-900 font-medium">Chi tiết</a>
                                        @if($exam->status === 'NEED_REVISION')
                                            <a href="{{ route('exams.revise', $exam->id) }}" class="text-amber-600 hover:text-amber-900 font-bold">Chỉnh sửa</a>
                                        @elseif($exam->status === 'DRAFT')
                                            <a href="{{ route('exams.build', $exam->id) }}" class="text-emerald-600 hover:text-emerald-900 font-medium">Chọn câu hỏi</a>
                                        @endif
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="6" class="px-6 py-8 text-center text-gray-400">Bạn chưa tạo đề thi nào.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>

        </div>
    </div>
</x-app-layout>
