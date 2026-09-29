<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Faculty;
use Illuminate\Http\Request;

class FacultyController extends Controller
{
    public function index()
    {
        $faculties = Faculty::all();
        return view('admin.faculties.index', compact('faculties'));
    }

    public function store(Request $request)
    {
        $request->validate(['name' => 'required|string|max:255', 'code' => 'required|string|max:50|unique:faculties']);
        Faculty::create($request->only(['name', 'code', 'description']));
        return back()->with('success', 'Đã thêm Khoa thành công!');
    }

    public function update(Request $request, Faculty $faculty)
    {
        $request->validate(['name' => 'required|string|max:255', 'code' => 'required|string|max:50|unique:faculties,code,' . $faculty->id]);
        $faculty->update($request->only(['name', 'code', 'description']));
        return back()->with('success', 'Đã cập nhật Khoa thành công!');
    }

    public function destroy(Faculty $faculty)
    {
        $faculty->delete();
        return back()->with('success', 'Đã xóa Khoa!');
    }
}
