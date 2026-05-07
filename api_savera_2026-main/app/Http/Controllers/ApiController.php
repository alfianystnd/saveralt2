<?php

namespace App\Http\Controllers;

use App\Helpers\LogHelper;
use App\Jobs\StoreUserMetricsJob;
use App\Models\Banner;
use App\Models\Company;
use App\Models\Department;
use App\Models\Device;
use App\Models\Employee;
use App\Models\Leave;
use App\Models\Mess;
use App\Models\NetworkReport;
use App\Models\Shift;
use App\Models\Summary;
use App\Models\Ticket;
use App\Support\MobileIngestRuntime;
use Carbon\Carbon;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Cache;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;
use JsonException;
use Illuminate\Validation\ValidationException;
use Throwable;

class ApiController extends Controller
{
    public function profile(Request $request)
    {
        [$company, $employee] = $this->resolveEmployeeContext($request);
        if (! $company) {
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        if (! $employee) {
            return response([
                'message' => 'Employee not found.',
            ], 404);
        }

        $cacheKey = $this->profileCacheKey($company->id, $request->user()->id);

        $payload = Cache::store($this->cacheStore())->remember($cacheKey, 60, function () use ($company, $employee, $request) {
            $user = $request->user()->toArray();
            $employee['department_name'] = (is_null($employee->department_id)) ? null : Department::query()->whereKey($employee->department_id)->value('name');
            $employee['mess_name'] = (is_null($employee->mess_id)) ? null : Mess::query()->whereKey($employee->mess_id)->value('name');
            $user['employee'] = $employee->toArray();
            $user['company_code'] = $company->code;
            $user['shift'] = Shift::query()->whereKey(1)->first()?->toArray();
            $user['device'] = (is_null($employee->device_id)) ? null : Device::query()->whereKey($employee->device_id)->first()?->toArray();
            if (in_array($request->user()->name, ['SAVERA', 'ROMI', 'ANDRE', 'OBIT', 'ANDI', 'HULAEPI', 'FAISAL', 'ROBI', 'IVAN', 'EREN', 'TABLET 1', 'TABLET 2', 'TABLET 3', 'TABLET 4'])) {
                $user['is_admin'] = 1;
            }

            return $user;
        });

        return response($payload);
    }

    public function avatar(Request $request)
    {
        $company = $this->resolveCompany($request);
        if (! $company) {
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        if ($request->isMethod('post')) {
            try {
                $request->validate([
                    'company_id' => 'required',
                    'employee_id' => 'required',
                    'photo' => 'required|image|mimes:jpeg,jpg,png,gif,svg|max:2048',
                ]);

                $photo = null;
                if ($request->hasFile('photo') && $request->file('photo')->isValid()) {
                    $photo = $request->file('photo')->storeAs(
                        'avatar',
                        $request->file('photo')->getClientOriginalName()
                    );
                }

                $employee = Employee::where('company_id', $company->id)
                    ->whereId($request->employee_id)
                    ->first();
                if (! $employee) {
                    return response([
                        'message' => 'Employee not found.',
                    ], 404);
                }

                $employee->photo = $photo;
                $employee->save();
                Cache::store($this->cacheStore())->forget($this->profileCacheKey($company->id, $request->user()->id));

                return response([
                    'message' => 'Successfully created',
                    'data' => $employee,
                ]);
            } catch (ValidationException $e) {
                return response([
                    'message' => $e->getMessage(),
                    'errors' => $e->errors(),
                ], $e->status);
            }
        }

        $photo = Employee::query()
            ->where('company_id', $company->id)
            ->where('user_id', $request->user()->id)
            ->value('photo');
        if (! $photo) {
            return response([
                'message' => 'Photo not found.',
            ], 404);
        }

        return redirect()->route('image', [$photo]);
    }

    public function device(Request $request, $mac = null)
    {
        if (is_null($mac)) {
            return response([
                'message' => 'Mac address not found.',
            ], 404);
        }

        $company = $this->resolveCompany($request);
        if (! $company) {
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        $cacheKey = $this->deviceCacheKey($company->id, (string) $mac);
        $device = Cache::store($this->cacheStore())->remember($cacheKey, 60, function () use ($company, $mac) {
            return Device::query()
                ->select(['id', 'company_id', 'mac_address', 'device_name', 'brand', 'auth_key', 'is_active'])
                ->where('company_id', $company->id)
                ->where('mac_address', $mac)
                ->first();
        });
        if (! $device) {
            return response([
                'message' => 'Your device\'s MAC address is unavailable.',
            ], 404);
        }

        $employee = Cache::store($this->cacheStore())->remember($cacheKey.':employee', 60, function () use ($company, $device) {
            return Employee::query()
                ->select(['id', 'code', 'fullname', 'department_id', 'mess_id', 'device_id', 'company_id', 'user_id', 'photo', 'job', 'status'])
                ->where('company_id', $company->id)
                ->where('device_id', $device->id)
                ->first();
        });
        if (! $employee) {
            return response([
                'message' => 'Your device is not yet bound to an account.',
            ], 404);
        }

        $device['employee'] = $employee;
        $device['employee']['department_name'] = (is_null($employee->department_id)) ? null : Department::query()->whereKey($employee->department_id)->value('name');
        $device['employee']['mess_name'] = (is_null($employee->mess_id)) ? null : Mess::query()->whereKey($employee->mess_id)->value('name');

        return response($device);
    }

    public function summary(Request $request)
    {
        $company = $this->resolveCompany($request);
        if (! $company) {
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        return $this->ingestMetrics(
            request: $request,
            company: $company,
            source: 'summary',
            validationRules: [
                'active' => 'required|numeric',
                'steps' => 'required|numeric',
                'heart_rate' => 'required|numeric',
                'distance' => 'required|numeric',
                'calories' => 'required|numeric',
                'spo2' => 'required|numeric',
                'stress' => 'required|numeric',
                'sleep' => 'required|numeric',
                'device_time' => 'required|string',
                'mac_address' => 'required|string',
                'employee_id' => 'required|numeric',
            ],
            metricMap: [
                'data_activity' => 'user_activity',
                'data_sleep' => 'user_sleep',
                'data_stress' => 'user_stress',
                'data_spo2' => 'user_spo2',
                'data_respiratory_rate' => 'user_respiratory_rate',
                'data_pai' => 'user_pai',
                'data_temperature' => 'user_temperature',
                'data_cycling' => 'user_cycling',
                'data_weight' => 'user_weight',
                'data_hrv_summary' => 'user_hrv_summary',
                'data_hrv_value' => 'user_hrv_value',
                'data_body_energy' => 'user_body_energy',
            ],
            payloadBuilder: fn (Request $request, Company $company, Device $device, Employee $employee): array => $this->buildSummaryIngestPayload($request, $company, $device, $employee)
        );
    }

    public function detail(Request $request)
    {
        $company = $this->resolveCompany($request);
        if (! $company) {
            // Logging error harian
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        return $this->ingestMetrics(
            request: $request,
            company: $company,
            source: 'detail',
            validationRules: [
                'device_time' => 'required|string',
                'mac_address' => 'required|string',
                'employee_id' => 'required|numeric',
            ],
            metricMap: [
                'data_activity' => 'user_activity',
                'data_sleep' => 'user_sleep',
                'data_stress' => 'user_stress',
                'data_spo2' => 'user_spo2',
                'data_respiratory_rate' => 'user_respiratory_rate',
                'data_pai' => 'user_pai',
                'data_temperature' => 'user_temperature',
                'data_cycling' => 'user_cycling',
                'data_weight' => 'user_weight',
                'data_heart_rate_max' => 'user_heart_rate_max',
                'data_heart_rate_resting' => 'user_heart_rate_resting',
                'data_heart_rate_manual' => 'user_heart_rate_manual',
                'data_hrv_summary' => 'user_hrv_summary',
                'data_hrv_value' => 'user_hrv_value',
                'data_body_energy' => 'user_body_energy',
            ],
            payloadBuilder: fn (Request $request, Company $company, Device $device, Employee $employee): array => $this->buildDetailIngestPayload($request, $company, $device, $employee)
        );
    }

    public function ingestWearable(Request $request)
    {
        $company = $this->resolveCompany($request);
        if (! $company) {
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        try {
            $validated = $request->validate([
                'upload_id' => 'required|string|max:120',
                'chunk_index' => 'required|integer|min:1',
                'chunk_count' => 'required|integer|min:1',
                'idempotency_key' => 'required|string|max:160',
                'sent_at' => 'required|integer|min:1',
                'device_id' => 'required|integer|min:1',
                'user_id' => 'required|integer|min:1',
                'date' => 'required|string|max:32',
                'counts' => 'nullable|array',
                'range' => 'nullable|array',
                'data' => 'required|array',
                'data.activity' => 'nullable|array',
                'data.sleep_sessions' => 'nullable|array',
                'data.spo2' => 'nullable|array',
                'data.stress' => 'nullable|array',
                'data.raw_fetch' => 'nullable|array',
                'payload_size_bytes' => 'nullable|integer|min:0',
                'payload_hash_sha256' => 'nullable|string|max:128',
            ]);
        } catch (ValidationException $e) {
            return response([
                'message' => $e->getMessage(),
                'errors' => $e->errors(),
            ], $e->status);
        }

        $user = $request->user();
        if (! $user || (int) $user->id !== (int) $validated['user_id']) {
            return response([
                'message' => 'User mismatch.',
            ], 403);
        }

        $device = Device::query()
            ->select(['id', 'company_id', 'mac_address'])
            ->whereKey((int) $validated['device_id'])
            ->where('company_id', $company->id)
            ->first();

        if (! $device) {
            return response([
                'message' => 'Device not found.',
            ], 404);
        }

        $employee = Employee::query()
            ->select(['id', 'user_id', 'device_id', 'company_id'])
            ->where('company_id', $company->id)
            ->where('user_id', (int) $validated['user_id'])
            ->orderByDesc('id')
            ->first();

        if (! $employee) {
            return response([
                'message' => 'Employee not found.',
            ], 404);
        }

        if ($employee->device_id !== null && (int) $employee->device_id !== (int) $device->id) {
            return response([
                'message' => 'Device mismatch for employee.',
            ], 422);
        }

        try {
            $datePath = str_replace('-', '/', substr((string) $validated['date'], 0, 10));
            $basePath = '/wearable_ingest/' . trim($datePath, '/') . '/' . Str::padLeft((string) $validated['user_id'], 20, '0') . '/' . $validated['upload_id'];
            $rawPayload = $request->getContent();
            $filesToWrite = $this->buildWearableIngestWriteQueue($validated, $basePath, $rawPayload);
            $this->dispatchMetricWriteJob($filesToWrite, 'wearable');

            return response([
                'message' => 'Successfully created',
                'data' => [
                    'upload_id' => $validated['upload_id'],
                    'stored_path' => ltrim($basePath, '/'),
                    'raw_fetch_files' => count(data_get($validated, 'data.raw_fetch.files', [])),
                    'device_id' => $device->id,
                    'user_id' => $validated['user_id'],
                ],
            ], 201);
        } catch (Throwable $e) {
            LogHelper::logError('Proses Wearable Ingest:', $e->getMessage());

            return response([
                'message' => 'Terjadi kesalahan saat memproses data wearable.',
            ], 500);
        }
    }

    public function networkStatus(Request $request)
    {
        $company = $this->resolveCompany($request);
        if (! $company) {
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        $mac = trim((string) $request->header('mac', ''));
        if ($mac === '') {
            return response([
                'message' => 'Mac address not found.',
            ], 404);
        }

        $device = $this->findDeviceByMac($company->id, $mac);
        if (! $device) {
            return response([
                'message' => 'Your device\'s MAC address is unavailable.',
            ], 404);
        }

        $status = NetworkReport::query()
            ->where('company_id', $company->id)
            ->where('mac_address', $mac)
            ->latest('reported_at')
            ->first();

        if (! $status) {
            return response([
                'message' => 'Network status not found.',
            ], 404);
        }

        return response($status);
    }

    public function networkReport(Request $request)
    {
        $company = $this->resolveCompany($request);
        if (! $company) {
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        try {
            $request->validate([
                'mac_address' => 'required|string',
                'network_type' => 'required|string',
                'is_metered' => 'required|boolean',
                'downlink_mbps' => 'required|numeric',
                'uplink_mbps' => 'required|numeric',
                'rtt_ms' => 'required|numeric',
                'device_signal_level' => 'required|integer',
                'device_time' => 'nullable|string',
            ]);
        } catch (ValidationException $e) {
            return response([
                'message' => $e->getMessage(),
                'errors' => $e->errors(),
            ], $e->status);
        }

        $device = $this->findDeviceByMac($company->id, (string) $request->input('mac_address'));
        if (! $device) {
            return response([
                'message' => 'Your device\'s MAC address is unavailable.',
            ], 404);
        }

        $employee = Employee::query()
            ->where('company_id', $company->id)
            ->where('device_id', $device->id)
            ->first();

        $networkReport = NetworkReport::query()->create([
            'company_id' => $company->id,
            'device_id' => $device->id,
            'employee_id' => $employee?->id,
            'user_id' => $employee?->user_id,
            'mac_address' => (string) $request->input('mac_address'),
            'network_type' => (string) $request->input('network_type'),
            'is_metered' => $request->boolean('is_metered'),
            'downlink_mbps' => (float) $request->input('downlink_mbps'),
            'uplink_mbps' => (float) $request->input('uplink_mbps'),
            'rtt_ms' => (int) $request->input('rtt_ms'),
            'device_signal_level' => (int) $request->input('device_signal_level'),
            'device_time' => $request->input('device_time') ? Carbon::parse((string) $request->input('device_time')) : null,
            'reported_at' => Carbon::now(),
        ]);

        return response([
            'message' => 'Successfully created',
            'data' => $networkReport,
        ], 201);
    }

    public function ticket(Request $request, $id = null)
    {
        $company = $this->resolveCompany($request);
        if (! $company) {
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        if (is_null($id)) {
            return response([
                'message' => 'Id not found.',
            ], 404);
        }

        $employee = Employee::where('company_id', $company->id)
            ->whereId($id)
            ->first();
        if (! $employee) {
            return response([
                'message' => 'Employee not found.',
            ], 404);
        }

        $summary = Summary::where('company_id', $company->id)
            ->where('employee_id', $employee->id)
            ->where('send_date', Carbon::now()->toDateString())
            ->latest('id')
            ->first();
        if (! $summary) {
            return response([
                'message' => 'Summary not found.',
            ], 404);
        }

        $shift = '-';
        $sector = '-';
        $area = '-';
        $type = '-';
        $unit = '-';
        $model = '-';
        $fleet = '-';
        $transport = '-';
        $day = '-';

        try {
            $lineup = DB::table('lineup_operator')
                ->where('tanggal', date('Y-m-d'))
                ->where('company_id', $company->id)
                ->where('nik', $employee->code)
                ->orderBy('no')
                ->first();

            if ($lineup) {
                if ($lineup->shift == null || $lineup->shift == '') {
                    $lineup->shift = '-';
                }
                if ($lineup->shift_detil == null || $lineup->shift_detil == '') {
                    $lineup->shift_detil = '-';
                }
                if ($lineup->unit == null || $lineup->unit == '') {
                    $lineup->unit = '-';
                }
                if ($lineup->tipe_unit == null || $lineup->tipe_unit == '') {
                    $lineup->tipe_unit = '-';
                }
                if ($lineup->model_unit == null || $lineup->model_unit == '') {
                    $lineup->model_unit = '-';
                }
                if ($lineup->fleet == null || $lineup->fleet == '') {
                    $lineup->fleet = '-';
                }
                if ($lineup->no_bus == null || $lineup->no_bus == '') {
                    $lineup->no_bus = '-';
                }
                if ($lineup->pit == null || $lineup->pit == '') {
                    $lineup->pit = '-';
                }
                if ($lineup->area == null || $lineup->area == '') {
                    $lineup->area = '-';
                }

                $shift = trim(str_replace('SHIFT', '', $lineup->shift_detil));
                $sector = trim($lineup->pit);
                $area = trim($lineup->area);
                $type = trim($lineup->tipe_unit);
                $unit = trim($lineup->unit);
                $model = trim($lineup->model_unit);
                $fleet = trim($lineup->fleet);
                $transport = trim($lineup->no_bus);
                $day = trim($lineup->shift);
            }
        } catch (Throwable $e) {
            LogHelper::logError('Proses Ticket Lineup:', $e->getMessage());
        }

        $summary['shift'] = $shift;
        $summary['hauler'] = $unit;
        $summary['loader'] = $fleet;
        $summary['transport'] = $transport;
        $summary['date'] = Carbon::parse($summary['send_date'])->format('d F Y');
        $summary['time'] = $summary['send_time'];
        $summary['sleep_text'] = '-';
        $summary['message'] = 'Minum Obat: '.($summary['is_fit1'] == 0 ? 'tidak' : 'ya').'
        Ada Masalah Konsentrasi: '.($summary['is_fit2'] == 0 ? 'tidak' : 'ya').'
        Siap Bekerja: '.($summary['is_fit3'] == 0 ? 'tidak' : 'ya').'
        ';

        try {
            Ticket::query()->updateOrCreate([
                'date' => $summary['send_date'],
                'employee_id' => $employee->id,
            ], [
                'date' => $summary['send_date'],
                'shift' => $shift,
                'code' => $employee->code,
                'fullname' => $employee->fullname,
                'job' => $employee->job,
                'sector' => $sector,
                'area' => $area,
                'type' => $type,
                'unit' => $unit,
                'model' => $model,
                'fleet' => $fleet,
                'transport' => $transport,
                'day' => $day,
                'employee_id' => $employee->id,
                'company_id' => $employee->company_id,
                'department_id' => $employee->department_id,
            ]);
        } catch (Throwable $e) {
            // Logging error harian
            LogHelper::logError('Proses Ticket:', $e->getMessage());

            return response()->json([
                'status' => 'error',
                'message' => 'Terjadi kesalahan saat menyimpan absensi',
            ], 500);
        }

        return response($summary);
    }

    public function leave(Request $request)
    {
        $company = $this->resolveCompany($request);
        if (! $company) {
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        try {
            $request->validate([
                'employee_id' => 'required',
                'type' => 'required|string',
                'phone' => 'required|string',
                'note' => 'required|string',
            ]);

            $employee = Employee::where('company_id', $company->id)
                ->whereId($request->employee_id)
                ->first();
            if (! $employee) {
                return response([
                    'message' => 'Employee not found.',
                ], 404);
            }

            $req = $request->all();
            $req['shift'] = '-';
            $req['date'] = Carbon::now()->toDateString();
            $req['code'] = $employee->code;
            $req['fullname'] = $employee->fullname;
            $req['job'] = $employee->job;
            $req['employee_id'] = $employee->id;
            $req['company_id'] = $employee->company_id;
            $req['department_id'] = $employee->department_id;

            Leave::query()->updateOrCreate([
                'date' => $req['date'],
                'employee_id' => $req['employee_id'],
                'type' => $req['type'],
                'phone' => $req['phone'],
                'note' => $req['note'],
            ], $req);

            return response([
                'message' => 'Successfully created',
                'data' => $req,
            ]);
        } catch (ValidationException $e) {
            return response([
                'message' => $e->getMessage(),
                'errors' => $e->errors(),
            ], $e->status);
        }
    }

    public function banner(Request $request)
    {
        try {
            $company = $this->resolveCompany($request);
            if (! $company) {
                return response([
                    'message' => 'Company not found.',
                ], 404);
            }

            /*$images = array_map(function ($val) {
                return 'http://savera_admin.idcapps.net/image/' . $val;*/
            $banners = Cache::store($this->cacheStore())->remember("banner:{$company->id}", 300, function () use ($company) {
                return Banner::where('company_id', $company->id)
                    ->orderBy('seq')
                    ->orderBy('id')
                    ->pluck('image')
                    ->toArray();
            });

            $images = array_map(function ($val) {
                return 'https://adminsavera.indexim.id/image/'.$val;
            }, $banners);

            return response($images)->header('Cache-Control', 'public, max-age=300');
        } catch (Throwable $e) {
            // Logging error harian
            LogHelper::logError('Proses Banner:', $e->getMessage());

            return response()->json([
                'status' => 'error',
                'message' => 'Terjadi kesalahan saat menyimpan absensi',
            ], 500);
        }
    }

    public function ranking(Request $request, $id = null)
    {
        $company = $this->resolveCompany($request);
        if (! $company) {
            return response([
                'message' => 'Company not found.',
            ], 404);
        }

        $cacheKey = 'ranking:' . $company->id . ':' . Carbon::now()->format('Y-m') . ':' . (string) $id;

        $cached = Cache::store($this->cacheStore())->get($cacheKey);
        if (is_array($cached)) {
            return response($cached);
        }

        // $query = "SELECT
        //     employee_id,
        //     EXTRACT(YEAR FROM send_date) AS year,
        //     EXTRACT(MONTH FROM send_date) AS month,
        //     SUM(sleep) AS total_sleep
        // FROM
        //     summaries
        // WHERE
        //     EXTRACT(YEAR FROM send_date) = EXTRACT(YEAR FROM CURRENT_DATE)
        //     AND EXTRACT(MONTH FROM send_date) = EXTRACT(MONTH FROM CURRENT_DATE)
        // GROUP BY
        //     employee_id,
        //     EXTRACT(YEAR FROM send_date),
        //     EXTRACT(MONTH FROM send_date)
        // ORDER BY
        //     total_sleep DESC;";

        $startOfMonth = Carbon::now()->startOfMonth()->toDateString();
        $startOfNextMonth = Carbon::now()->startOfMonth()->addMonth()->toDateString();

        $data = DB::table('summaries')
            ->join('employees', 'summaries.employee_id', '=', 'employees.id')
            ->select(
                'summaries.employee_id',
                'employees.code',
                'employees.fullname',
                DB::raw('EXTRACT(YEAR FROM send_date) AS year'),
                DB::raw('EXTRACT(MONTH FROM send_date) AS month'),
                DB::raw('SUM(sleep) AS total_sleep'),
                DB::raw('AVG(sleep) AS average_sleep'),
                DB::raw('COUNT(*) AS count_data')
            )
            ->where('summaries.company_id', $company->id)
            ->where('employees.company_id', $company->id)
            ->whereNull('summaries.deleted_at')
            ->whereNull('employees.deleted_at')
            ->where('send_date', '>=', $startOfMonth)
            ->where('send_date', '<', $startOfNextMonth)
            ->groupBy('summaries.employee_id', 'employees.code', 'employees.fullname', DB::raw('EXTRACT(YEAR FROM send_date)'), DB::raw('EXTRACT(MONTH FROM send_date)'))
            ->orderByDesc(DB::raw('AVG(sleep)'))
            ->get();

        $total = 0;
        $rank = 0;
        $total_average_sleep = 0;
        foreach ($data as $item) {
            $average_sleep = $item->average_sleep;
            $hours = floor($average_sleep / 60);
            $minutes = $average_sleep % 60;
            $item->average_sleep_hour = sprintf('%02d:%02d', $hours, $minutes);
            $total++;
            if ($id == $item->employee_id) {
                $rank = $total;
            }
            $total_average_sleep = $total_average_sleep + $average_sleep;
        }

        // Hindari division by zero saat tidak ada data
        if ($total === 0) {
            $payload = [
                'message' => 'ok',
                'total' => 0,
                'rank' => 0,
                'average' => '00:00',
                'date' => Carbon::now()->format('d M Y'),
                'data' => [],
            ];

            Cache::store($this->cacheStore())->put($cacheKey, $payload, 300);

            return response($payload);
        }

        $data = $data->take(10);
        $average_total = $total_average_sleep / $total;
        $hours = floor($average_total / 60);
        $minutes = $average_total % 60;

        $payload = [
            'message' => 'ok',
            'total' => $total,
            'rank' => $rank,
            'average' => sprintf('%02d:%02d', $hours, $minutes),
            'date' => Carbon::now()->format('d M Y'),
            'data' => $data,
        ];

        Cache::store($this->cacheStore())->put($cacheKey, $payload, 300);

        return response($payload);
    }

    private function profileCacheKey(int $companyId, int $userId): string
    {
        return "profile:{$companyId}:{$userId}";
    }

    private function deviceCacheKey(int $companyId, string $macAddress): string
    {
        return 'device:' . $companyId . ':' . Str::of($macAddress)->lower()->replace(':', '');
    }

    private function findCompanyByCode(?string $code): ?Company
    {
        if (! $code) {
            return null;
        }

        return Company::query()
            ->select(['id', 'code'])
            ->where('code', $code)
            ->first();
    }

    private function resolveCompany(Request $request): ?Company
    {
        $headerCode = trim((string) $request->header('company', ''));
        if ($headerCode !== '') {
            $company = $this->findCompanyByCode($headerCode);
            if ($company) {
                return $company;
            }
        }

        [$company, ] = $this->resolveEmployeeContext($request);
        if ($company) {
            return $company;
        }

        $user = $request->user();
        if (! $user) {
            return null;
        }

        $employeeCompanyId = Employee::query()
            ->where('user_id', $user->id)
            ->whereNotNull('company_id')
            ->orderBy('id')
            ->value('company_id');
        if (! $employeeCompanyId) {
            return null;
        }

        return Company::query()
            ->select(['id', 'code'])
            ->whereKey($employeeCompanyId)
            ->first();
    }

    /**
     * @return array{0: Company|null, 1: Employee|null}
     */
    private function resolveEmployeeContext(Request $request): array
    {
        $user = $request->user();
        if (! $user) {
            return [null, null];
        }

        $headerCode = trim((string) $request->header('company', ''));
        $headerCompany = $headerCode !== '' ? $this->findCompanyByCode($headerCode) : null;

        $employeeQuery = Employee::query()
            ->select(['id', 'code', 'fullname', 'department_id', 'mess_id', 'device_id', 'company_id', 'user_id', 'photo', 'job', 'status'])
            ->where('user_id', $user->id);

        if ($headerCompany) {
            $employeeQuery->where('company_id', $headerCompany->id);
        }

        $employee = $employeeQuery
            ->whereNotNull('company_id')
            ->orderByDesc('id')
            ->first();

        if (! $employee) {
            $lookupName = Str::lower(trim((string) $user->name));
            $lookupEmail = Str::lower(trim((string) $user->email));

            $employeeFallbackQuery = Employee::query()
                ->select(['id', 'code', 'fullname', 'department_id', 'mess_id', 'device_id', 'company_id', 'user_id', 'photo', 'job', 'status'])
                ->whereNull('user_id')
                ->whereNotNull('company_id')
                ->where(function ($inner) use ($lookupName, $lookupEmail) {
                    if ($lookupName !== '') {
                        $inner->orWhereRaw('LOWER(code) = ?', [$lookupName]);
                        $inner->orWhereRaw('LOWER(fullname) = ?', [$lookupName]);
                    }

                    if ($lookupEmail !== '') {
                        $inner->orWhereRaw('LOWER(email) = ?', [$lookupEmail]);
                    }
                });

            if ($headerCompany) {
                $employeeFallbackQuery->where('company_id', $headerCompany->id);
            }

            $employee = $employeeFallbackQuery
                ->orderByDesc('id')
                ->first();

            if ($employee) {
                Employee::query()
                    ->whereKey($employee->id)
                    ->whereNull('user_id')
                    ->update(['user_id' => $user->id]);
                $employee->user_id = $user->id;
            }
        }

        if ($employee) {
            $company = Company::query()
                ->select(['id', 'code'])
                ->whereKey($employee->company_id)
                ->first();

            return [$company, $employee];
        }

        if ($headerCompany) {
            return [$headerCompany, null];
        }

        return [null, null];
    }

    private function findDeviceByMac(int $companyId, string $macAddress): ?Device
    {
        return Device::query()
            ->select(['id', 'company_id', 'mac_address'])
            ->where('company_id', $companyId)
            ->where('mac_address', $macAddress)
            ->first();
    }

    private function lockEmployeeByCompanyAndId(int $companyId, int $employeeId): ?Employee
    {
        return Employee::query()
            ->select(['id', 'user_id', 'company_id'])
            ->whereKey($employeeId)
            ->where('company_id', $companyId)
            ->lockForUpdate()
            ->first();
    }

    /**
     * @param  array<string, string>  $metricMap
     * @return array<int, array{path: string, contents: string}>
     */
    private function buildMetricWriteQueue(Request $request, array $metricMap, string $file): array
    {
        $filesToWrite = [];

        foreach ($metricMap as $pathPrefix => $requestKey) {
            $filesToWrite[] = [
                'path' => $pathPrefix.$file,
                'contents' => $this->normalizeMetricPayload($request->input($requestKey, '[]')),
            ];
        }

        return $filesToWrite;
    }

    private function normalizeMetricPayload(mixed $payload): string
    {
        if (is_string($payload)) {
            $payload = trim($payload);
            if ($payload === '') {
                return '[]';
            }

            try {
                $decoded = json_decode($payload, true, 512, JSON_THROW_ON_ERROR);

                if (! is_array($decoded)) {
                    return '[]';
                }

                return json_encode($decoded, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
            } catch (JsonException) {
                return '[]';
            }
        }

        if (is_array($payload)) {
            try {
                return json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
            } catch (JsonException) {
                return '[]';
            }
        }

        return '[]';
    }

    private function cacheStore(): string
    {
        return MobileIngestRuntime::cacheStore('file');
    }

    private function lockStore(): string
    {
        return MobileIngestRuntime::lockStore($this->cacheStore());
    }

    /**
    * @param  array<int, array{path: string, contents: string, normalize?: bool}>  $filesToWrite
     */
    private function dispatchMetricWriteJob(array $filesToWrite, string $source): void
    {
        $mode = MobileIngestRuntime::dispatchMode();
        $job = new StoreUserMetricsJob($filesToWrite, $source);

        if ($mode === 'sync') {
            dispatch_sync($job);
            return;
        }

        if ($mode === 'queue' || ($mode === 'auto' && MobileIngestRuntime::usesAsyncQueue())) {
            dispatch($job);
            return;
        }

        dispatch($job)->afterResponse();
    }

    /**
     * @param  array<string, mixed>  $payload
     * @return array<int, array{path: string, contents: string, normalize?: bool}>
     */
    private function buildWearableIngestWriteQueue(array $payload, string $basePath, string $rawPayload): array
    {
        $filesToWrite = [
            [
                'path' => $basePath . '/payload_raw.json',
                'contents' => $rawPayload,
                'normalize' => false,
            ],
            [
                'path' => $basePath . '/payload.json',
                'contents' => json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR),
            ],
            [
                'path' => $basePath . '/meta.json',
                'contents' => json_encode([
                    'upload_id' => $payload['upload_id'] ?? null,
                    'chunk_index' => $payload['chunk_index'] ?? null,
                    'chunk_count' => $payload['chunk_count'] ?? null,
                    'idempotency_key' => $payload['idempotency_key'] ?? null,
                    'sent_at' => $payload['sent_at'] ?? null,
                    'user_id' => $payload['user_id'] ?? null,
                    'device_id' => $payload['device_id'] ?? null,
                    'date' => $payload['date'] ?? null,
                    'counts' => $payload['counts'] ?? null,
                    'range' => $payload['range'] ?? null,
                    'payload_size_bytes' => $payload['payload_size_bytes'] ?? null,
                    'payload_hash_sha256' => $payload['payload_hash_sha256'] ?? null,
                ], JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR),
            ],
        ];

        $dataFiles = [
            'activity' => data_get($payload, 'data.activity', []),
            'sleep_sessions' => data_get($payload, 'data.sleep_sessions', []),
            'spo2' => data_get($payload, 'data.spo2', []),
            'stress' => data_get($payload, 'data.stress', []),
            'raw_fetch' => data_get($payload, 'data.raw_fetch', []),
        ];

        foreach ($dataFiles as $name => $contents) {
            $filesToWrite[] = [
                'path' => $basePath . '/data/' . $name . '.json',
                'contents' => json_encode($contents, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR),
            ];
        }

        return $filesToWrite;
    }

    /**
     * @param  array<string, string>  $validationRules
     * @param  array<string, string>  $metricMap
     * @param  callable(Request, Company, Device, Employee): array{data: array, file: string}  $payloadBuilder
     */
    private function ingestMetrics(Request $request, Company $company, string $source, array $validationRules, array $metricMap, callable $payloadBuilder)
    {
        try {
            $request->validate($validationRules);
        } catch (ValidationException $e) {
            LogHelper::logError('Proses '.ucfirst($source).':', $e->getMessage());

            return response([
                'message' => $e->getMessage(),
                'errors' => $e->errors(),
            ], $e->status);
        }

        try {
            $employeeId = (int) $request->input('employee_id');
            $deviceKey = Str::of((string) $request->input('mac_address'))->lower()->replace(':', '');
            $lockKey = "ingest:{$company->id}:{$employeeId}:{$deviceKey}:{$source}";
            $lock = Cache::store($this->lockStore())->lock($lockKey, 30);

            if (! $lock->get()) {
                return response([
                    'message' => 'Data sedang diproses. Silakan coba ulang.',
                ], 429);
            }

            try {
                $result = DB::transaction(function () use ($request, $company, $payloadBuilder, $metricMap, $source) {
                $device = $this->findDeviceByMac($company->id, (string) $request->input('mac_address'));
                if (! $device) {
                    return response([
                        'message' => 'Your device\'s MAC address is unavailable.',
                    ], 404);
                }

                $employee = $this->lockEmployeeByCompanyAndId($company->id, (int) $request->input('employee_id'));
                if (! $employee) {
                    return response([
                        'message' => 'Employee not found.',
                    ], 404);
                }

                if ($employee->user_id === null) {
                    return response([
                        'message' => 'User not found.',
                    ], 404);
                }

                $payload = $payloadBuilder($request, $company, $device, $employee);
                if (! isset($payload['data'], $payload['file'])) {
                    return response([
                        'message' => 'Invalid ingest payload.',
                    ], 500);
                }

                return [
                    'data' => $payload['data'],
                    'file' => $payload['file'],
                    'source' => $source,
                ];
                });

                if ($result instanceof \Illuminate\Http\JsonResponse || $result instanceof \Illuminate\Http\Response) {
                    return $result;
                }

                $filesToWrite = $this->buildMetricWriteQueue($request, $metricMap, $result['file']);
                $this->dispatchMetricWriteJob($filesToWrite, $result['source']);

                return response([
                    'message' => 'Successfully created',
                    'data' => $result['data'],
                ]);
            } finally {
                $lock->release();
            }
        } catch (Throwable $e) {
            LogHelper::logError('Proses '.ucfirst($source).':', $e->getMessage());

            return response([
                'message' => 'Terjadi kesalahan saat memproses data.',
            ], 500);
        }
    }

    /**
     * @return array{data: array<string, mixed>, file: string}
     */
    private function buildSummaryIngestPayload(Request $request, Company $company, Device $device, Employee $employee): array
    {
        $req = $request->only((new Summary())->getFillable());
        $req['user_id'] = $employee->user_id;
        $req['company_id'] = $company->id;
        $req['device_id'] = $device->id;
        $req['send_date'] = Carbon::now()->toDateString();
        $req['send_time'] = Carbon::now()->toTimeString();
        $req['sleep_type'] = $request->input('sleep_type', 'night') ?? 'night';

        Summary::query()->updateOrCreate(
            [
                'user_id' => $req['user_id'],
                'send_date' => $req['send_date'],
                'sleep_type' => $req['sleep_type'],
            ],
            $req
        );

        $file = Carbon::parse($req['send_date'])->format('/Y/m/d/').Str::padLeft($req['user_id'], 20, '0').'.json';

        return [
            'data' => $req,
            'file' => $file,
        ];
    }

    /**
     * @return array{data: array<string, mixed>, file: string}
     */
    private function buildDetailIngestPayload(Request $request, Company $company, Device $device, Employee $employee): array
    {
        $req = $request->only([
            'device_time',
            'mac_address',
            'app_version',
            'employee_id',
        ]);
        $req['user_id'] = $employee->user_id;
        $req['device_id'] = $device->id;

        $file = '/'.Str::replace('-', '/', Str::substr($req['device_time'], 0, 10)).'/'.Str::padLeft($req['user_id'], 20, '0').'.json';

        return [
            'data' => $req,
            'file' => $file,
        ];
    }
}
