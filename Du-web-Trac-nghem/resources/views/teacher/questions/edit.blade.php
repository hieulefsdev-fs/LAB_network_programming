<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Chỉnh sửa câu hỏi #' . $question->id) }}
            </h2>
            <a href="{{ route('questions.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Quay lại danh sách
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-4xl mx-auto sm:px-6 lg:px-8">
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm p-6 sm:p-8">
                <form action="{{ route('questions.update', $question->id) }}" method="POST" enctype="multipart/form-data" class="space-y-6">
                    @csrf
                    @method('PUT')

                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Môn học <span class="text-red-500">*</span></label>
                            <select name="subject_id" required class="w-full border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm">
                                @foreach($subjects as $subj)
                                    <option value="{{ $subj->id }}" {{ old('subject_id', $question->subject_id) == $subj->id ? 'selected' : '' }}>
                                        [{{ $subj->code }}] {{ $subj->name }}
                                    </option>
                                @endforeach
                            </select>
                        </div>

                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Mức độ khó <span class="text-red-500">*</span></label>
                            <select name="difficulty" required class="w-full border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm">
                                <option value="easy" {{ old('difficulty', $question->difficulty) == 'easy' ? 'selected' : '' }}>Dễ</option>
                                <option value="medium" {{ old('difficulty', $question->difficulty) == 'medium' ? 'selected' : '' }}>Trung bình</option>
                                <option value="hard" {{ old('difficulty', $question->difficulty) == 'hard' ? 'selected' : '' }}>Khó</option>
                            </select>
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Nội dung câu hỏi <span class="text-red-500">*</span></label>
                        <textarea name="content" rows="4" required class="w-full border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm">{{ old('content', $question->content) }}</textarea>
                    </div>

                    <!-- Upload ảnh bản vẽ kiến trúc -->
                    <div class="p-4 bg-purple-50 rounded-lg border border-purple-200">
                        <label class="block text-sm font-bold text-purple-900 mb-1">Hình ảnh / Bản vẽ minh họa</label>
                        @if($question->image)
                            <div class="mb-3">
                                <img src="{{ asset('storage/' . $question->image) }}" alt="Bản vẽ câu hỏi" class="max-h-48 rounded border bg-white p-1">
                                <label class="inline-flex items-center mt-2 text-xs text-red-600 font-semibold cursor-pointer">
                                    <input type="checkbox" name="remove_image" value="1" class="rounded text-red-600 mr-1">
                                    Xóa hình ảnh này
                                </label>
                            </div>
                        @endif
                        <input type="file" name="image" accept="image/*" class="w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-md file:border-0 file:text-xs file:font-semibold file:bg-purple-600 file:text-white hover:file:bg-purple-700 cursor-pointer">
                    </div>

                    <!-- Các lựa chọn đáp án -->
                    <div class="space-y-4">
                        <label class="block text-sm font-bold text-gray-700">Các đáp án lựa chọn &bull; <span class="text-indigo-600 font-semibold">Tích chọn đáp án ĐÚNG</span> <span class="text-red-500">*</span></label>

                        @php
                            $optionsList = $question->options->values();
                            $correctIndex = $optionsList->search(fn($o) => $o->is_correct);
                            if ($correctIndex === false) $correctIndex = 0;
                            $letters = ['A', 'B', 'C', 'D'];
                        @endphp

                        @for($i = 0; $i < max(4, count($optionsList)); $i++)
                            <div class="flex items-center space-x-3 p-3 bg-gray-50 rounded-lg border border-gray-200">
                                <div class="flex items-center">
                                    <input type="radio" name="correct_option" value="{{ $i }}" {{ old('correct_option', $correctIndex) == $i ? 'checked' : '' }} required class="h-5 w-5 text-indigo-600 focus:ring-indigo-500">
                                </div>
                                <span class="font-bold text-gray-700 w-6">{{ $letters[$i] ?? ($i+1) }}.</span>
                                <input type="text" name="options[{{ $i }}]" value="{{ old('options.' . $i, $optionsList[$i]->content ?? '') }}" required placeholder="Nội dung đáp án..." class="flex-grow text-sm border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500">
                            </div>
                        @endfor
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Giải thích đáp án (Tùy chọn)</label>
                        <textarea name="explanation" rows="2" class="w-full border-gray-300 rounded-md shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm">{{ old('explanation', $question->explanation) }}</textarea>
                    </div>

                    <div class="flex justify-end space-x-3 pt-4 border-t border-gray-100">
                        <a href="{{ route('questions.index') }}" class="px-5 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 text-sm font-semibold rounded-md transition">
                            Hủy bỏ
                        </a>
                        <button type="submit" class="px-6 py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold rounded-md shadow transition">
                            Cập nhật câu hỏi
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</x-app-layout>
