<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Quản lý Đề thi của Giảng viên') }}
            </h2>
            <a href="{{ route('exams.create') }}" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-md shadow transition">
                + Soạn đề thi mới
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Lọc đề thi -->
            <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm">
                <form action="{{ route('exams.index') }}" method="GET" class="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <div>
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Môn học</label>
                        <select name="subject_id" class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Tất cả môn học --</option>
                            @foreach($subjects as $subj)
                                <option value="{{ $subj->id }}" {{ request('subject_id') == $subj->id ? 'selected' : '' }}>
                                    [{{ $subj->code }}] {{ $subj->name }}
                                </option>
                            @endforeach
                        </select>
                    </div>

                    <div>
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Trạng thái phê duyệt</label>
                        <select name="status" class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Tất cả trạng thái --</option>
                            <option value="DRAFT" {{ request('status') == 'DRAFT' ? 'selected' : '' }}>Bản nháp</option>
                            <option value="SUBMITTED" {{ request('status') == 'SUBMITTED' ? 'selected' : '' }}>Đã gửi duyệt</option>
                            <option value="NEED_REVISION" {{ request('status') == 'NEED_REVISION' ? 'selected' : '' }}>Yêu cầu chỉnh sửa</option>
                            <option value="APPROVED" {{ request('status') == 'APPROVED' ? 'selected' : '' }}>Đã duyệt (Phê duyệt)</option>
                        </select>
                    </div>

                    <div class="flex items-end space-x-2">
                        <button type="submit" class="w-full px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-md transition">
                            Lọc danh sách
                        </button>
                        <a href="{{ route('exams.index') }}" class="px-3 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-medium rounded-md transition">
                            Đặt lại
                        </a>
                    </div>
                </form>
            </div>

            <!-- Bảng danh sách đề thi -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Mã đề / Tên đề</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-center font-semibold">Số câu hỏi</th>
                                <th class="px-6 py-3 text-center font-semibold">Thời lượng</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($exams as $exam)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4">
                                        <div class="font-bold text-gray-900">{{ $exam->title }}</div>
                                        <div class="text-xs text-gray-400 font-mono">Mã: {{ $exam->code ?: 'DE-' . $exam->id }} &bull; Điểm tối đa: {{ $exam->total_points }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-gray-600 font-medium">
                                        {{ $exam->subject->name ?? 'N/A' }}
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-bold {{ $exam->questions->count() > 0 ? 'bg-indigo-100 text-indigo-800' : 'bg-red-100 text-red-800' }}">
                                            {{ $exam->questions->count() }} câu
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-center text-gray-600 font-medium">
                                        {{ $exam->duration_minutes }} phút
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @if($exam->status === 'APPROVED')
                                            <span class="inline-flex px-2.5 py-1 rounded-full text-xs font-bold bg-green-100 text-green-800 border border-green-200">
                                                ✅ Đã duyệt
                                            </span>
                                        @elseif($exam->status === 'NEED_REVISION')
                                            <span class="inline-flex px-2.5 py-1 rounded-full text-xs font-bold bg-amber-100 text-amber-800 border border-amber-200">
                                                ⚠️ Yêu cầu sửa
                                            </span>
                                        @elseif($exam->status === 'SUBMITTED' || $exam->status === 'REVIEWING')
                                            <span class="inline-flex px-2.5 py-1 rounded-full text-xs font-bold bg-blue-100 text-blue-800 border border-blue-200">
                                                ⏳ Đang chờ duyệt
                                            </span>
                                        @else
                                            <span class="inline-flex px-2.5 py-1 rounded-full text-xs font-bold bg-gray-100 text-gray-700 border border-gray-200">
                                                📝 Bản nháp
                                            </span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-right space-x-1 whitespace-nowrap">
                                        <a href="{{ route('exams.show', $exam->id) }}" class="text-xs px-2.5 py-1.5 bg-gray-100 text-gray-700 hover:bg-gray-200 rounded font-semibold transition">
                                            Xem chi tiết
                                        </a>

                                        @if($exam->status === 'DRAFT')
                                            <a href="{{ route('exams.build', $exam->id) }}" class="text-xs px-2.5 py-1.5 bg-indigo-50 text-indigo-700 hover:bg-indigo-100 rounded font-semibold transition">
                                                Chọn câu hỏi
                                            </a>
                                            <form action="{{ route('exams.submit_review', $exam->id) }}" method="POST" class="inline" onsubmit="return confirm('Bạn có chắc chắn muốn nộp đề thi này cho Phòng Quản lý kiểm duyệt?');">
                                                @csrf
                                                <button type="submit" class="text-xs px-2.5 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded font-semibold transition">
                                                    Nộp duyệt
                                                </button>
                                            </form>
                                        @elseif($exam->status === 'NEED_REVISION')
                                            <a href="{{ route('exams.revise', $exam->id) }}" class="text-xs px-2.5 py-1.5 bg-amber-600 hover:bg-amber-700 text-white rounded font-bold transition">
                                                Sửa & Nộp lại
                                            </a>
                                        @elseif($exam->status === 'APPROVED')
                                            <a href="{{ route('exams.results', $exam->id) }}" class="text-xs px-2.5 py-1.5 bg-purple-50 text-purple-700 hover:bg-purple-100 rounded font-semibold transition">
                                                Kết quả thi
                                            </a>
                                        @endif

                                        @if($exam->status !== 'APPROVED')
                                            <form action="{{ route('exams.destroy', $exam->id) }}" method="POST" class="inline" onsubmit="return confirm('Xóa đề thi này?');">
                                                @csrf
                                                @method('DELETE')
                                                <button type="submit" class="text-xs px-2 py-1.5 text-red-600 hover:text-red-800 font-semibold">
                                                    Xóa
                                                </button>
                                            </form>
                                        @endif
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="6" class="px-6 py-12 text-center text-gray-400">Bạn chưa có đề thi nào trong danh sách.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>

                @if($exams->hasPages())
                    <div class="p-4 border-t border-gray-200 bg-gray-50">
                        {{ $exams->links() }}
                    </div>
                @endif
            </div>

        </div>
    </div>
</x-app-layout>
