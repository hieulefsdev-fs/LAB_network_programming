<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Subject;
use App\Models\Major;
use Illuminate\Http\Request;

class SubjectController extends Controller
{
    public function index()
    {
        $subjects = Subject::with('major.faculty')->get();
        $majors = Major::with('faculty')->get();
        return view('admin.subjects.index', compact('subjects', 'majors'));
    }

    public function store(Request $request)
    {
        $request->validate(['name' => 'required|string|max:255', 'code' => 'required|string|max:50|unique:subjects', 'major_id' => 'required|exists:majors,id', 'credits' => 'required|integer|min:1']);
        Subject::create($request->only(['name', 'code', 'major_id', 'credits', 'description']));
        return back()->with('success', 'Đã thêm Môn học thành công!');
    }

    public function update(Request $request, Subject $subject)
    {
        $request->validate(['name' => 'required|string|max:255', 'code' => 'required|string|max:50|unique:subjects,code,' . $subject->id, 'major_id' => 'required|exists:majors,id', 'credits' => 'required|integer|min:1']);
        $subject->update($request->only(['name', 'code', 'major_id', 'credits', 'description']));
        return back()->with('success', 'Đã cập nhật Môn học thành công!');
    }

    public function destroy(Subject $subject)
    {
        $subject->delete();
        return back()->with('success', 'Đã xóa Môn học!');
    }
}
