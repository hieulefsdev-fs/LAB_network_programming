<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Major;
use App\Models\Faculty;
use Illuminate\Http\Request;

class MajorController extends Controller
{
    public function index()
    {
        $majors = Major::with('faculty')->get();
        $faculties = Faculty::all();
        return view('admin.majors.index', compact('majors', 'faculties'));
    }

    public function store(Request $request)
    {
        $request->validate(['name' => 'required|string|max:255', 'code' => 'required|string|max:50|unique:majors', 'faculty_id' => 'required|exists:faculties,id']);
        Major::create($request->only(['name', 'code', 'faculty_id', 'description']));
        return back()->with('success', 'Đã thêm Ngành thành công!');
    }

    public function update(Request $request, Major $major)
    {
        $request->validate(['name' => 'required|string|max:255', 'code' => 'required|string|max:50|unique:majors,code,' . $major->id, 'faculty_id' => 'required|exists:faculties,id']);
        $major->update($request->only(['name', 'code', 'faculty_id', 'description']));
        return back()->with('success', 'Đã cập nhật Ngành thành công!');
    }

    public function destroy(Major $major)
    {
        $major->delete();
        return back()->with('success', 'Đã xóa Ngành!');
    }
}
