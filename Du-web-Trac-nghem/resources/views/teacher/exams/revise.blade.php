<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ __('Chỉnh sửa & Nộp lại đề thi') }}
                </h2>
                <div class="text-xs text-gray-500 font-mono mt-0.5">
                    Đề: {{ $exam->title }} (Phiên bản {{ $exam->version }})
                </div>
            </div>
            <a href="{{ route('exams.index') }}" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                &larr; Quay lại danh sách
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-4xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Hộp phản hồi từ Phòng Quản lý -->
            <div class="bg-amber-50 border-l-4 border-amber-500 p-6 rounded-r-xl shadow-sm">
                <div class="flex items-start">
                    <div class="flex-shrink-0 text-amber-500 text-2xl">
                        ⚠️
                    </div>
                    <div class="ml-4 flex-grow">
                        <h3 class="text-base font-bold text-amber-900">
                            Nội dung yêu cầu chỉnh sửa từ Phòng Quản lý:
                        </h3>
                        <div class="mt-2 text-sm text-amber-800 bg-white p-4 rounded-lg border border-amber-200 font-medium">
                            "{{ $exam->review_feedback }}"
                        </div>
                        <p class="mt-2 text-xs text-amber-700">
                            Vui lòng điều chỉnh lại cấu trúc câu hỏi hoặc thông tin đề thi phía dưới, sau đó nhấn <strong>"Nộp lại đề thi"</strong> để Phòng Quản lý kiểm duyệt lại.
                        </p>
                    </div>
                </div>
            </div>

            <!-- Các hành động chỉnh sửa -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="bg-white p-6 rounded-xl border border-gray-200 shadow-sm flex flex-col justify-between">
                    <div>
                        <h4 class="font-bold text-gray-800 mb-2">1. Thay đổi thông tin chung</h4>
                        <p class="text-xs text-gray-500 mb-4">Thay đổi tên đề thi, thời gian làm bài hoặc điểm số nếu có yêu cầu.</p>
                    </div>
                    <a href="{{ route('exams.edit', $exam->id) }}" class="inline-block text-center px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-800 text-xs font-semibold rounded-md transition">
                        Chỉnh sửa thông tin chung &rarr;
                    </a>
                </div>

                <div class="bg-white p-6 rounded-xl border border-gray-200 shadow-sm flex flex-col justify-between">
                    <div>
                        <h4 class="font-bold text-gray-800 mb-2">2. Cấu trúc lại danh sách câu hỏi</h4>
                        <p class="text-xs text-gray-500 mb-4">Hiện có {{ $exam->questions->count() }} câu hỏi. Thêm/bớt hoặc thay thế các câu hỏi theo yêu cầu.</p>
                    </div>
                    <a href="{{ route('exams.build', $exam->id) }}" class="inline-block text-center px-4 py-2 bg-indigo-50 hover:bg-indigo-100 text-indigo-700 text-xs font-semibold rounded-md border border-indigo-200 transition">
                        Chọn lại câu hỏi &rarr;
                    </a>
                </div>
            </div>

            <!-- Nộp lại đề thi -->
            <div class="bg-white p-6 rounded-xl border border-gray-200 shadow-sm text-center">
                <h4 class="text-base font-bold text-gray-800 mb-2">Hoàn tất chỉnh sửa đề thi?</h4>
                <p class="text-sm text-gray-500 max-w-lg mx-auto mb-6">
                    Sau khi bạn nhấn "Nộp lại đề thi", đề thi sẽ chuyển sang trạng thái <strong>Đã gửi duyệt (SUBMITTED)</strong> và Phòng Quản lý sẽ nhận được thông báo để kiểm tra lại.
                </p>
                <form action="{{ route('exams.submit_review', $exam->id) }}" method="POST">
                    @csrf
                    <button type="submit" class="px-8 py-3 bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-base rounded-lg shadow-lg transition">
                        📤 Nộp lại đề thi cho Phòng Quản lý
                    </button>
                </form>
            </div>

        </div>
    </div>
</x-app-layout>
