<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                {{ __('Quản lý Kỳ thi') }}
            </h2>
            <a href="{{ route('examination.periods.create') }}" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-md shadow transition">
                + Thêm kỳ thi mới
            </a>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8">
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Tên kỳ thi</th>
                                <th class="px-6 py-3 text-left font-semibold">Năm học & Học kỳ</th>
                                <th class="px-6 py-3 text-center font-semibold">Thời gian tổ chức</th>
                                <th class="px-6 py-3 text-center font-semibold">Số ca thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Trạng thái</th>
                                <th class="px-6 py-3 text-right font-semibold">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($periods as $p)
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-bold text-gray-900">{{ $p->name }}</td>
                                    <td class="px-6 py-4 text-gray-600">{{ $p->academic_year }} &bull; {{ $p->semester }}</td>
                                    <td class="px-6 py-4 text-center text-xs text-gray-600">
                                        {{ $p->start_date ? \Carbon\Carbon::parse($p->start_date)->format('d/m/Y') : '--' }}
                                        đến
                                        {{ $p->end_date ? \Carbon\Carbon::parse($p->end_date)->format('d/m/Y') : '--' }}
                                    </td>
                                    <td class="px-6 py-4 text-center font-bold text-indigo-700">
                                        {{ $p->sessions_count }} ca
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold
                                            @if($p->status === 'ongoing') bg-green-100 text-green-800
                                            @elseif($p->status === 'completed' || $p->status === 'closed') bg-gray-100 text-gray-800
                                            @else bg-blue-100 text-blue-800 @endif">
                                            {{ $p->status }}
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-right space-x-2">
                                        <a href="{{ route('examination.periods.edit', $p->id) }}" class="text-xs font-semibold text-blue-600 hover:text-blue-800">Sửa</a>
                                        <form action="{{ route('examination.periods.destroy', $p->id) }}" method="POST" class="inline" onsubmit="return confirm('Xóa kỳ thi này?');">
                                            @csrf
                                            @method('DELETE')
                                            <button type="submit" class="text-xs font-semibold text-red-600 hover:text-red-800">Xóa</button>
                                        </form>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="6" class="px-6 py-12 text-center text-gray-400">Chưa có kỳ thi nào được tạo.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>

                @if($periods->hasPages())
                    <div class="p-4 border-t border-gray-200 bg-gray-50">
                        {{ $periods->links() }}
                    </div>
                @endif
            </div>
        </div>
    </div>
</x-app-layout>
