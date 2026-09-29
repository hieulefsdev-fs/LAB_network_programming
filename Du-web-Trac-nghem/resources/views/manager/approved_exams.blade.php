<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Kho Đề thi Chính thức đã Phê duyệt') }}
            </h2>
            <a href="{{ route('manager.exams.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Danh sách duyệt đề
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Bộ lọc -->
            <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm">
                <form action="{{ route('manager.approved_exams') }}" method="GET" class="grid grid-cols-1 md:grid-cols-4 gap-4">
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
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Giảng viên biên soạn</label>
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
                        <label class="block text-xs font-bold text-gray-600 uppercase mb-1">Từ khóa</label>
                        <input type="text" name="search" value="{{ request('search') }}" placeholder="Tên đề, mã đề..." class="w-full text-sm border-gray-300 rounded-md">
                    </div>

                    <div class="flex items-end space-x-2">
                        <button type="submit" class="w-full px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Tìm kiếm kho đề
                        </button>
                        <a href="{{ route('manager.approved_exams') }}" class="px-3 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-medium rounded-md transition">
                            Đặt lại
                        </a>
                    </div>
                </form>
            </div>

            <!-- Bảng danh sách đề thi đã duyệt -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Mã đề / Tên đề</th>
                                <th class="px-6 py-3 text-left font-semibold">Môn học</th>
                                <th class="px-6 py-3 text-left font-semibold">Giảng viên</th>
                                <th class="px-6 py-3 text-center font-semibold">Số câu</th>
                                <th class="px-6 py-3 text-center font-semibold">Thời lượng</th>
                                <th class="px-6 py-3 text-center font-semibold">Ngày phê duyệt</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($exams as $exam)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4">
                                        <div class="font-bold text-gray-900">{{ $exam->title }}</div>
                                        <div class="text-xs text-gray-400 font-mono">Mã: {{ $exam->code }}</div>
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
                                    <td class="px-6 py-4 text-center text-xs text-emerald-700 font-semibold">
                                        {{ $exam->updated_at->format('d/m/Y H:i') }}
                                    </td>
                                    <td class="px-6 py-4 text-right space-x-1 whitespace-nowrap">
                                        <a href="{{ route('manager.exams.show', $exam->id) }}" class="px-3 py-1.5 bg-gray-100 hover:bg-gray-200 text-gray-800 rounded text-xs font-semibold transition">
                                            Xem chi tiết
                                        </a>
                                        <button type="button" onclick="openShuffle('{{ $exam->id }}', '{{ $exam->code }}')" class="px-3 py-1.5 bg-purple-50 text-purple-700 hover:bg-purple-100 rounded text-xs font-semibold border border-purple-200 transition">
                                            🔀 Trộn đề
                                        </button>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="7" class="px-6 py-12 text-center text-gray-400">Chưa có đề thi nào trong kho đã duyệt.</td>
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

    <!-- Modal Shuffle chung -->
    <div id="generalShuffleModal" class="hidden fixed inset-0 bg-black bg-opacity-50 z-50 flex items-center justify-center p-4">
        <div class="bg-white rounded-xl max-w-md w-full p-6 shadow-xl">
            <h3 class="font-bold text-lg text-gray-800 mb-2">Trộn đề thi & Tạo mã đề hoán vị mới</h3>
            <p class="text-xs text-gray-500 mb-4">Hệ thống sẽ đảo ngẫu nhiên thứ tự câu hỏi để tạo đề thi mới cho phòng thi.</p>
            <form id="generalShuffleForm" method="POST">
                @csrf
                <div class="mb-4">
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Mã đề hoán vị mới <span class="text-red-500">*</span></label>
                    <input type="text" id="variantCodeInput" name="variant_code" required class="w-full text-sm border-gray-300 rounded-md">
                </div>
                <div class="flex justify-end space-x-2">
                    <button type="button" onclick="document.getElementById('generalShuffleModal').classList.add('hidden')" class="px-4 py-2 bg-gray-200 text-gray-700 text-sm font-semibold rounded-md">Hủy</button>
                    <button type="submit" class="px-5 py-2 bg-purple-600 hover:bg-purple-700 text-white text-sm font-bold rounded-md">Tạo mã đề</button>
                </div>
            </form>
        </div>
    </div>

    <script>
        function openShuffle(examId, currentCode) {
            const form = document.getElementById('generalShuffleForm');
            form.action = '/manager/exams/' + examId + '/shuffle';
            document.getElementById('variantCodeInput').value = currentCode + '-B';
            document.getElementById('generalShuffleModal').classList.remove('hidden');
        }
    </script>
</x-app-layout>
