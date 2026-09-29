<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Danh sách Tiếp nhận & Thẩm định Đề thi') }}
            </h2>
            <a href="{{ route('manager.approved_exams') }}" class="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded-md shadow transition">
                🗂️ Kho đề thi đã duyệt
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Bộ lọc -->
            <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm">
                <form action="{{ route('manager.exams.index') }}" method="GET" class="grid grid-cols-1 md:grid-cols-4 gap-4">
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
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Giảng viên nộp đề</label>
                        <select name="teacher_id" class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Tất cả giảng viên --</option>
                            @foreach($teachers as $t)
                                <option value="{{ $t->id }}" {{ request('teacher_id') == $t->id ? 'selected' : '' }}>
                                    {{ $t->name }}
                                </option>
                            @endforeach
                        </select>
                    </div>

                    <div>
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Trạng thái</label>
                        <select name="status" class="w-full text-sm border-gray-300 rounded-md">
                            <option value="">-- Tất cả trạng thái --</option>
                            <option value="SUBMITTED" {{ request('status') == 'SUBMITTED' ? 'selected' : '' }}>Mới gửi</option>
                            <option value="REVIEWING" {{ request('status') == 'REVIEWING' ? 'selected' : '' }}>Đang kiểm tra</option>
                            <option value="NEED_REVISION" {{ request('status') == 'NEED_REVISION' ? 'selected' : '' }}>Yêu cầu sửa</option>
                            <option value="APPROVED" {{ request('status') == 'APPROVED' ? 'selected' : '' }}>Đã duyệt</option>
                        </select>
                    </div>

                    <div class="flex items-end space-x-2">
                        <button type="submit" class="w-full px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Lọc đề thi
                        </button>
                        <a href="{{ route('manager.exams.index') }}" class="px-3 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-medium rounded-md transition">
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
                                <th class="px-6 py-3 text-left font-semibold">Tên đề thi</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-left font-semibold">Giảng viên</th>
                                <th class="px-6 py-3 text-center font-semibold">Số câu</th>
                                <th class="px-6 py-3 text-center font-semibold">Ngày gửi</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($exams as $exam)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-bold text-gray-900">
                                        <div>{{ $exam->title }}</div>
                                        <div class="text-xs text-gray-400 font-mono">Mã: {{ $exam->code ?: 'DE-' . $exam->id }} &bull; Điểm: {{ $exam->total_points }}</div>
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
                                    <td class="px-6 py-4 text-center text-xs text-gray-500">
                                        {{ $exam->updated_at->format('d/m/Y H:i') }}
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @if($exam->status === 'APPROVED')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-green-100 text-green-800">Đã duyệt</span>
                                        @elseif($exam->status === 'NEED_REVISION')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-amber-100 text-amber-800">Yêu cầu sửa</span>
                                        @elseif($exam->status === 'SUBMITTED')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-blue-100 text-blue-800">Mới gửi</span>
                                        @elseif($exam->status === 'REVIEWING')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-indigo-100 text-indigo-800">Đang kiểm tra</span>
                                        @else
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-gray-100 text-gray-800">{{ $exam->status }}</span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        <a href="{{ route('manager.exams.show', $exam->id) }}" class="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded text-xs font-semibold shadow transition">
                                            Xem & Thẩm định &rarr;
                                        </a>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="7" class="px-6 py-12 text-center text-gray-400">Không tìm thấy đề thi nào.</td>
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
