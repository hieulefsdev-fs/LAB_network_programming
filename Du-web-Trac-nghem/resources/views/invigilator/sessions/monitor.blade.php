<x-app-layout>
    <x-slot name="header">
        <div class="flex justify-between items-center">
            <div>
                <h2 class="font-bold text-2xl text-gray-800 leading-tight">
                    {{ __('Giám sát Phòng thi: ' . $room->code) }}
                </h2>
                <div class="text-xs text-gray-500 font-mono mt-0.5">
                    Ca thi: {{ $session->title }} &bull; Môn: {{ $session->subject->name ?? 'N/A' }} &bull; Sức chứa: {{ $room->capacity }} máy
                </div>
            </div>
            <div class="flex items-center space-x-3">
                <a href="{{ route('invigilator.dashboard') }}" class="px-3 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-semibold rounded-md transition">
                    &larr; Bàn làm việc
                </a>
                <button type="button" onclick="document.getElementById('incidentModal').classList.remove('hidden')" class="px-3 py-2 bg-amber-600 hover:bg-amber-700 text-white text-xs font-bold rounded-md shadow transition">
                    ⚠️ Lập biên bản sự cố
                </button>
                <button type="button" onclick="document.getElementById('violationModal').classList.remove('hidden')" class="px-3 py-2 bg-red-600 hover:bg-red-700 text-white text-xs font-bold rounded-md shadow transition">
                    🚨 Lập biên bản vi phạm
                </button>
            </div>
        </div>
    </x-slot>

    <div class="py-8">
        <div class="max-w-7xl mx-auto sm:px-6 lg:px-8 space-y-6">

            <!-- Thống kê nhanh phòng thi -->
            <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm text-center">
                    <span class="text-xs font-bold text-gray-400 uppercase">Tổng thí sinh phòng</span>
                    <span class="text-2xl font-black text-gray-800 block mt-1">{{ $candidates->count() }} SV</span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm text-center">
                    <span class="text-xs font-bold text-emerald-600 uppercase">Đã vào / Đang thi</span>
                    <span class="text-2xl font-black text-emerald-600 block mt-1">
                        {{ $attempts->where('status', 'in_progress')->count() }} SV
                    </span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm text-center">
                    <span class="text-xs font-bold text-blue-600 uppercase">Đã nộp bài</span>
                    <span class="text-2xl font-black text-blue-600 block mt-1">
                        {{ $attempts->whereIn('status', ['submitted', 'auto_submitted'])->count() }} SV
                    </span>
                </div>
                <div class="bg-white rounded-xl border border-gray-200 p-4 shadow-sm text-center">
                    <span class="text-xs font-bold text-red-600 uppercase">Cảnh báo vi phạm</span>
                    <span class="text-2xl font-black text-red-600 block mt-1">
                        {{ $violations->count() }} biên bản
                    </span>
                </div>
            </div>

            <!-- Danh sách Thí sinh & Điểm danh & Giám sát làm bài -->
            <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-base text-gray-800">Danh sách thí sinh & Trạng thái làm bài trực tiếp</h3>
                    <button onclick="window.location.reload()" class="text-xs font-semibold text-indigo-600 hover:underline">
                        🔄 Làm mới dữ liệu
                    </button>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-gray-500 uppercase text-xs">
                            <tr>
                                <th class="px-6 py-3 text-left font-semibold">Chỗ / SBD</th>
                                <th class="px-6 py-3 text-left font-semibold">MSSV / Sinh viên</th>
                                <th class="px-6 py-3 text-center font-semibold">Xác nhận dự thi</th>
                                <th class="px-6 py-3 text-center font-semibold">Tiến độ làm bài</th>
                                <th class="px-6 py-3 text-center font-semibold">Cảnh báo Tab</th>
                                <th class="px-6 py-3 text-right font-semibold">Điểm danh</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100 bg-white">
                            @forelse($candidates as $cand)
                                @php
                                    $att = $attempts[$cand->student_id] ?? null;
                                @endphp
                                <tr class="hover:bg-gray-50">
                                    <td class="px-6 py-4 font-mono font-bold text-indigo-700">
                                        {{ $cand->seat_number ?: '--' }}
                                    </td>
                                    <td class="px-6 py-4">
                                        <div class="font-bold text-gray-900">{{ $cand->student->name }}</div>
                                        <div class="text-xs text-gray-400 font-mono">{{ $cand->student->code ?: $cand->student->email }}</div>
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        <span class="inline-flex px-2.5 py-0.5 rounded-full text-xs font-bold
                                            @if($cand->check_in_status === 'checked_in') bg-green-100 text-green-800
                                            @elseif($cand->check_in_status === 'absent') bg-red-100 text-red-800
                                            @elseif($cand->check_in_status === 'disqualified') bg-gray-200 text-gray-800
                                            @else bg-yellow-100 text-yellow-800 @endif">
                                            {{ $cand->check_in_label }}
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @if(!$att)
                                            <span class="text-xs text-gray-400 font-medium">Chưa vào thi</span>
                                        @elseif($att->status === 'in_progress')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-amber-100 text-amber-800 animate-pulse">
                                                Đang làm bài
                                            </span>
                                        @elseif($att->status === 'submitted' || $att->status === 'auto_submitted')
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-blue-100 text-blue-800">
                                                Đã nộp bài ({{ $att->completed_at ? \Carbon\Carbon::parse($att->completed_at)->format('H:i') : '' }})
                                            </span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-center">
                                        @if($att && $att->cheat_count > 0)
                                            <span class="inline-flex px-2 py-0.5 rounded-full text-xs font-bold bg-red-100 text-red-800">
                                                ⚠️ {{ $att->cheat_count }} lần rời Tab
                                            </span>
                                        @else
                                            <span class="text-xs text-gray-400">Bình thường</span>
                                        @endif
                                    </td>
                                    <td class="px-6 py-4 text-right">
                                        <!-- Form điểm danh nhanh -->
                                        <form action="{{ route('invigilator.candidates.checkin', $cand->id) }}" method="POST" class="inline-flex items-center space-x-1">
                                            @csrf
                                            <select name="check_in_status" class="text-xs border-gray-300 rounded p-1">
                                                <option value="not_checked_in" {{ $cand->check_in_status == 'not_checked_in' ? 'selected' : '' }}>Chưa xác nhận</option>
                                                <option value="checked_in" {{ $cand->check_in_status == 'checked_in' ? 'selected' : '' }}>Đã xác nhận</option>
                                                <option value="absent" {{ $cand->check_in_status == 'absent' ? 'selected' : '' }}>Vắng thi</option>
                                                <option value="disqualified" {{ $cand->check_in_status == 'disqualified' ? 'selected' : '' }}>Không đủ ĐK</option>
                                            </select>
                                            <button type="submit" class="px-2 py-1 bg-gray-200 hover:bg-gray-300 text-gray-800 text-xs font-semibold rounded">
                                                Lưu
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            @empty
                                <tr>
                                    <td colspan="6" class="px-6 py-12 text-center text-gray-400">Chưa có thí sinh nào trong phòng này.</td>
                                </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Biên bản sự cố & Vi phạm đã lập -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <!-- Danh sách vi phạm -->
                <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
                    <h4 class="font-bold text-base text-red-800 mb-3 flex items-center">
                        <span class="mr-2">🚨</span> Biên bản vi phạm quy chế ({{ $violations->count() }})
                    </h4>
                    <div class="space-y-3">
                        @forelse($violations as $v)
                            <div class="p-3 bg-red-50 border border-red-200 rounded-lg text-xs">
                                <div class="flex justify-between font-bold text-red-900">
                                    <span>{{ $v->student->name ?? 'N/A' }} ({{ $v->student->code ?? '' }})</span>
                                    <span>Xử lý: {{ $v->penalty_applied }}</span>
                                </div>
                                <div class="text-gray-700 mt-1">Lỗi: {{ $v->violation_type }} &bull; {{ $v->description }}</div>
                                <div class="text-gray-400 text-right mt-1 font-mono">{{ $v->created_at->format('H:i d/m/Y') }}</div>
                            </div>
                        @empty
                            <p class="text-sm text-gray-400 italic">Chưa có biên bản vi phạm nào.</p>
                        @endforelse
                    </div>
                </div>

                <!-- Danh sách sự cố -->
                <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
                    <h4 class="font-bold text-base text-amber-800 mb-3 flex items-center">
                        <span class="mr-2">⚠️</span> Biên bản sự cố kỹ thuật ({{ $incidents->count() }})
                    </h4>
                    <div class="space-y-3">
                        @forelse($incidents as $inc)
                            <div class="p-3 bg-amber-50 border border-amber-200 rounded-lg text-xs">
                                <div class="flex justify-between font-bold text-amber-900">
                                    <span>{{ $inc->title }}</span>
                                    <span>{{ $inc->status }}</span>
                                </div>
                                <div class="text-gray-700 mt-1">{{ $inc->description }}</div>
                                <div class="text-gray-400 text-right mt-1 font-mono">{{ $inc->created_at->format('H:i d/m/Y') }}</div>
                            </div>
                        @empty
                            <p class="text-sm text-gray-400 italic">Chưa có sự cố nào được ghi nhận.</p>
                        @endforelse
                    </div>
                </div>
            </div>

        </div>
    </div>

    <!-- Modal Lập Biên bản Vi phạm -->
    <div id="violationModal" class="hidden fixed inset-0 bg-black bg-opacity-50 z-50 flex items-center justify-center p-4">
        <div class="bg-white rounded-xl max-w-lg w-full p-6 shadow-xl">
            <h3 class="font-bold text-lg text-red-800 mb-3">Lập Biên bản Vi phạm Quy chế Thi</h3>
            <form action="{{ route('invigilator.sessions.violation', [$session->id, $room->id]) }}" method="POST" class="space-y-4">
                @csrf
                <div>
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Thí sinh vi phạm <span class="text-red-500">*</span></label>
                    <select name="student_id" required class="w-full text-sm border-gray-300 rounded-md">
                        <option value="">-- Chọn thí sinh --</option>
                        @foreach($candidates as $c)
                            <option value="{{ $c->student_id }}">
                                {{ $c->seat_number ?: '--' }} &bull; {{ $c->student->name }} ({{ $c->student->code ?: $c->student->email }})
                            </option>
                        @endforeach
                    </select>
                </div>

                <div>
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Loại vi phạm <span class="text-red-500">*</span></label>
                    <select name="violation_type" required class="w-full text-sm border-gray-300 rounded-md">
                        <option value="Mang tài liệu vào phòng thi">Mang tài liệu vào phòng thi</option>
                        <option value="Sử dụng thiết bị di động / tai nghe">Sử dụng thiết bị di động / tai nghe</option>
                        <option value="Chuyển tab / Mở trình duyệt khác nhiều lần">Chuyển tab / Mở trình duyệt khác nhiều lần</option>
                        <option value="Nhìn trộm bài thí sinh khác">Nhìn trộm bài thí sinh khác</option>
                        <option value="Trao đổi làm mất trật tự phòng thi">Trao đổi làm mất trật tự phòng thi</option>
                        <option value="Khác">Hành vi vi phạm khác</option>
                    </select>
                </div>

                <div>
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Mô tả chi tiết vi phạm <span class="text-red-500">*</span></label>
                    <textarea name="description" rows="3" required placeholder="Ghi nhận rõ thời gian và tang vật nếu có..." class="w-full text-sm border-gray-300 rounded-md"></textarea>
                </div>

                <div>
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Hình thức xử lý đề xuất <span class="text-red-500">*</span></label>
                    <select name="penalty_applied" required class="w-full text-sm border-gray-300 rounded-md">
                        <option value="warning">Nhắc nhở / Cảnh cáo</option>
                        <option value="deduct_50">Trừ 50% số điểm bài thi</option>
                        <option value="disqualify">Đình chỉ thi / Hủy bài thi</option>
                    </select>
                </div>

                <div class="flex justify-end space-x-2 pt-2">
                    <button type="button" onclick="document.getElementById('violationModal').classList.add('hidden')" class="px-4 py-2 bg-gray-200 text-gray-700 text-sm font-semibold rounded-md">Hủy</button>
                    <button type="submit" class="px-5 py-2 bg-red-600 hover:bg-red-700 text-white text-sm font-bold rounded-md">Lưu biên bản vi phạm</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Modal Lập Biên bản Sự cố -->
    <div id="incidentModal" class="hidden fixed inset-0 bg-black bg-opacity-50 z-50 flex items-center justify-center p-4">
        <div class="bg-white rounded-xl max-w-lg w-full p-6 shadow-xl">
            <h3 class="font-bold text-lg text-amber-800 mb-3">Lập Biên bản Sự cố Phòng thi</h3>
            <form action="{{ route('invigilator.sessions.incident', [$session->id, $room->id]) }}" method="POST" class="space-y-4">
                @csrf
                <div>
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Tiêu đề sự cố <span class="text-red-500">*</span></label>
                    <input type="text" name="title" required placeholder="Mất kết nối mạng / Máy tính khởi động lại / Mất điện..." class="w-full text-sm border-gray-300 rounded-md">
                </div>

                <div>
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Thí sinh liên quan (Nếu có)</label>
                    <select name="student_id" class="w-full text-sm border-gray-300 rounded-md">
                        <option value="">-- Sự cố chung cả phòng --</option>
                        @foreach($candidates as $c)
                            <option value="{{ $c->student_id }}">
                                {{ $c->seat_number ?: '--' }} &bull; {{ $c->student->name }}
                            </option>
                        @endforeach
                    </select>
                </div>

                <div>
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Mô tả sự cố & Biện pháp khắc phục <span class="text-red-500">*</span></label>
                    <textarea name="description" rows="3" required placeholder="Mô tả sự cố và phương án xử lý (đổi máy, bù giờ...)..." class="w-full text-sm border-gray-300 rounded-md"></textarea>
                </div>

                <div>
                    <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Trạng thái xử lý <span class="text-red-500">*</span></label>
                    <select name="status" required class="w-full text-sm border-gray-300 rounded-md">
                        <option value="open">Đang xảy ra (Chờ hỗ trợ IT)</option>
                        <option value="resolving">Đang khắc phục</option>
                        <option value="resolved">Đã giải quyết xong</option>
                    </select>
                </div>

                <div class="flex justify-end space-x-2 pt-2">
                    <button type="button" onclick="document.getElementById('incidentModal').classList.add('hidden')" class="px-4 py-2 bg-gray-200 text-gray-700 text-sm font-semibold rounded-md">Hủy</button>
                    <button type="submit" class="px-5 py-2 bg-amber-600 hover:bg-amber-700 text-white text-sm font-bold rounded-md">Lưu biên bản sự cố</button>
                </div>
            </form>
        </div>
    </div>
</x-app-layout>
