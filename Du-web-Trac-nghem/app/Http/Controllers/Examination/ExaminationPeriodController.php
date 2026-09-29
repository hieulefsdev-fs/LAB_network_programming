<?php

namespace App\Http\Controllers\Examination;

use App\Http\Controllers\Controller;
use App\Models\ExaminationPeriod;
use App\Services\ActivityLogger;
use Illuminate\Http\Request;

class ExaminationPeriodController extends Controller
{
    public function index()
    {
        $periods = ExaminationPeriod::withCount('sessions')->latest()->paginate(10);
        return view('examination.periods.index', compact('periods'));
    }

    public function create()
    {
        return view('examination.periods.create');
    }

    public function store(Request $request)
    {
        $request->validate([
            'name' => 'required|string|max:255',
            'academic_year' => 'required|string|max:50',
            'semester' => 'required|string|max:50',
            'start_date' => 'required|date',
            'end_date' => 'required|date|after_or_equal:start_date',
            'description' => 'nullable|string',
        ]);

        $period = ExaminationPeriod::create([
            'name' => $request->name,
            'academic_year' => $request->academic_year,
            'semester' => $request->semester,
            'start_date' => $request->start_date,
            'end_date' => $request->end_date,
            'description' => $request->description,
            'status' => 'upcoming',
            'created_by' => auth()->id(),
        ]);

        ActivityLogger::log('create_examination_period', $period, "Tạo kỳ thi mới: {$period->name}");

        return redirect()->route('examination.periods.index')->with('success', 'Đã tạo kỳ thi thành công!');
    }

    public function edit(ExaminationPeriod $period)
    {
        return view('examination.periods.edit', compact('period'));
    }

    public function update(Request $request, ExaminationPeriod $period)
    {
        $request->validate([
            'name' => 'required|string|max:255',
            'academic_year' => 'required|string|max:50',
            'semester' => 'required|string|max:50',
            'start_date' => 'required|date',
            'end_date' => 'required|date|after_or_equal:start_date',
            'status' => 'required|in:upcoming,ongoing,completed,closed',
            'description' => 'nullable|string',
        ]);

        $period->update($request->all());

        ActivityLogger::log('update_examination_period', $period, "Cập nhật kỳ thi: {$period->name}");

        return redirect()->route('examination.periods.index')->with('success', 'Đã cập nhật thông tin kỳ thi!');
    }

    public function destroy(ExaminationPeriod $period)
    {
        if ($period->sessions()->count() > 0) {
            return back()->with('error', 'Kỳ thi đã có các ca thi trực thuộc, không thể xóa!');
        }

        $period->delete();
        ActivityLogger::log('delete_examination_period', $period, "Xóa kỳ thi: {$period->name}");

        return redirect()->route('examination.periods.index')->with('success', 'Đã xóa kỳ thi thành công!');
    }
}
