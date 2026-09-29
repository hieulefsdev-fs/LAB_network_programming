<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Soạn đề thi mới') }}
            </h2>
            <a href="{{ route('exams.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Quay lại danh sách
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-3xl mx-auto sm:px-6 lg:px-8">
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6 sm:p-8">
                <form action="{{ route('exams.store') }}" method="POST" class="space-y-6">
                    @csrf

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Tên đề thi <span class="text-red-500">*</span></label>
                        <input type="text" name="title" value="{{ old('title') }}" required placeholder="Ví dụ: Đề thi Giữa kỳ - Kiến trúc Phần mềm" class="w-full text-sm border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                    </div>

                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Mã đề (Tùy chọn)</label>
                            <input type="text" name="code" value="{{ old('code') }}" placeholder="Ví dụ: DE-SE201-01" class="w-full text-sm border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                            <span class="text-xs text-gray-400">Nếu để trống, hệ thống sẽ tự sinh mã đề.</span>
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Môn học <span class="text-red-500">*</span></label>
                            <select name="subject_id" required class="w-full text-sm border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                                <option value="">-- Chọn môn học --</option>
                                @foreach($subjects as $subj)
                                    <option value="{{ $subj->id }}" {{ old('subject_id') == $subj->id ? 'selected' : '' }}>
                                        [{{ $subj->code }}] {{ $subj->name }}
                                    </option>
                                @endforeach
                            </select>
                        </div>
                    </div>

                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Thời gian làm bài (Phút) <span class="text-red-500">*</span></label>
                            <input type="number" name="duration_minutes" value="{{ old('duration_minutes', 60) }}" min="5" max="300" required class="w-full text-sm border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Tổng điểm đề thi <span class="text-red-500">*</span></label>
                            <input type="number" step="0.5" name="total_points" value="{{ old('total_points', 10) }}" min="1" max="100" required class="w-full text-sm border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                        </div>
                    </div>

                    <div class="p-4 bg-indigo-50 border border-indigo-100 rounded-lg text-xs text-indigo-800">
                        <strong>Lưu ý quy trình:</strong> Sau khi tạo thông tin đề thi, bạn sẽ được chuyển đến bước chọn các câu hỏi từ ngân hàng câu hỏi. Khi hoàn thành cấu trúc đề, bạn hãy nhấn nút <strong>"Nộp duyệt"</strong> để chuyển đề thi đến Phòng Quản lý thẩm định.
                    </div>

                    <div class="flex justify-end space-x-3 pt-4 border-t border-gray-100">
                        <a href="{{ route('exams.index') }}" class="px-5 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-semibold rounded-md transition">
                            Hủy bỏ
                        </a>
                        <button type="submit" class="px-6 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Tiếp tục: Chọn câu hỏi &rarr;
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</x-app-layout>
