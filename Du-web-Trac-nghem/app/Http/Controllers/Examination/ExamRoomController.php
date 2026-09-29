<?php

namespace App\Http\Controllers\Examination;

use App\Http\Controllers\Controller;
use App\Models\ExamRoom;
use App\Services\ActivityLogger;
use Illuminate\Http\Request;

class ExamRoomController extends Controller
{
    public function index()
    {
        $rooms = ExamRoom::latest()->paginate(15);
        return view('examination.rooms.index', compact('rooms'));
    }

    public function create()
    {
        return view('examination.rooms.create');
    }

    public function store(Request $request)
    {
        $request->validate([
            'code' => 'required|string|max:50|unique:exam_rooms,code',
            'name' => 'required|string|max:255',
            'capacity' => 'required|integer|min:1|max:500',
            'location' => 'nullable|string|max:255',
            'status' => 'required|in:available,maintenance,busy',
        ]);

        $room = ExamRoom::create($request->all());
        ActivityLogger::log('create_exam_room', $room, "Tạo phòng thi: {$room->name} ({$room->code})");

        return redirect()->route('examination.rooms.index')->with('success', 'Đã thêm phòng thi thành công!');
    }

    public function edit(ExamRoom $room)
    {
        return view('examination.rooms.edit', compact('room'));
    }

    public function update(Request $request, ExamRoom $room)
    {
        $request->validate([
            'code' => 'required|string|max:50|unique:exam_rooms,code,' . $room->id,
            'name' => 'required|string|max:255',
            'capacity' => 'required|integer|min:1|max:500',
            'location' => 'nullable|string|max:255',
            'status' => 'required|in:available,maintenance,busy',
        ]);

        $room->update($request->all());
        ActivityLogger::log('update_exam_room', $room, "Cập nhật phòng thi: {$room->name}");

        return redirect()->route('examination.rooms.index')->with('success', 'Đã cập nhật thông tin phòng thi!');
    }

    public function destroy(ExamRoom $room)
    {
        if ($room->sessionRooms()->count() > 0) {
            return back()->with('error', 'Phòng thi đã được xếp vào các ca thi, không thể xóa!');
        }

        $room->delete();
        ActivityLogger::log('delete_exam_room', $room, "Xóa phòng thi: {$room->code}");

        return redirect()->route('examination.rooms.index')->with('success', 'Đã xóa phòng thi thành công!');
    }
}
