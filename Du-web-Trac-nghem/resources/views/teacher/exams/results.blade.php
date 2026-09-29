<x-app-layout>
    <x-slot name="header">
        <h2 class="font-semibold text-xl text-gray-800 leading-tight">
            Kết quả Đề thi: {{ $exam->title }}
        </h2>
    </x-slot>

    <div class="py-12">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8">
            <div class="bg-white overflow-hidden shadow-sm sm:rounded-lg">
                <div class="p-6 text-gray-900">
                    <div class="flex justify-between items-center mb-6">
                        <div class="flex items-center space-x-4">
                            <a href="{{ route('exams.index') }}" class="text-gray-500 hover:text-gray-700">
                                ← Quay lại
                            </a>
                            <h3 class="text-lg font-bold">Bảng điểm Sinh viên</h3>
                        </div>
                        <a href="{{ route('exams.export_csv', $exam->id) }}" class="bg-green-600 hover:bg-green-700 text-white font-bold py-2 px-4 rounded shadow">
                            Xuất Điểm (CSV)
                        </a>
                    </div>

                    <table class="min-w-full divide-y divide-gray-200 border">
                        <thead class="bg-gray-50">
                            <tr>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Sinh viên</th>
                                <th class="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Điểm số</th>
                                <th class="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Số lần Gian lận</th>
                                <th class="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Thời gian nộp</th>
                            </tr>
                        </thead>
                        <tbody class="bg-white divide-y divide-gray-200">
                            @forelse($attempts as $attempt)
                            <tr class="hover:bg-gray-50">
                                <td class="px-6 py-4 whitespace-nowrap">
                                    <div class="font-bold text-gray-800">{{ $attempt->student->name ?? 'N/A' }}</div>
                                    <div class="text-sm text-gray-500">{{ $attempt->student->email ?? 'N/A' }}</div>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-center">
                                    <span class="text-xl font-bold {{ $attempt->total_score >= 5 ? 'text-green-600' : 'text-red-600' }}">
                                        {{ $attempt->total_score }}
                                    </span>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-center">
                                    @if($attempt->cheat_count > 0)
                                        <span class="px-3 py-1 bg-red-100 text-red-800 rounded-full font-bold">
                                            {{ $attempt->cheat_count }} lần
                                        </span>
                                    @else
                                        <span class="text-green-500 font-bold">0</span>
                                    @endif
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-right text-sm text-gray-500">
                                    {{ \Carbon\Carbon::parse($attempt->completed_at)->format('H:i d/m/Y') }}
                                </td>
                            </tr>
                            @empty
                            <tr>
                                <td colspan="4" class="px-6 py-8 text-center text-gray-500">Chưa có sinh viên nào nộp bài thi này.</td>
                            </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</x-app-layout>
