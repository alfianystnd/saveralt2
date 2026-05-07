<?php

namespace App\Http\Controllers;

use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Log;

class ArticleController extends Controller
{
    /**
     * Get articles filtered by type, company_id
     * Sorted by updated_at descending (latest first)
     * Returns formatted data matching mobile expectations
     */
    public function index(Request $request)
    {
        try {
            $companyId = $request->query('company_id');
            $employeeId = $request->query('employee_id');
            $type = $request->query('type');

            // Validate required parameters
            if (!$companyId || !$type) {
                return response()->json([
                    'status' => 'error',
                    'message' => 'Missing required parameters: company_id, type'
                ], 400);
            }

            // Query articles from database filtered by type and company
            $articlesQuery = DB::table('articles')
                ->where('type', '=', $type)
                ->where('company_id', '=', $companyId)
                ->where('status', '!=', 0) // Only published articles (status != 0)
                ->whereNull('deleted_at');

            $articlesData = $articlesQuery
                ->orderBy('updated_at', 'DESC')
                ->get();

            // Format response for mobile
            $formattedArticles = [];
            foreach ($articlesData as $article) {
                // Build proper image URL - use savera-admin (hyphen) instead of savera_admin (underscore)
                // or build from local storage path
                $imageUrl = $article->image_url ?? $article->image ?? '';
                if ($imageUrl && !filter_var($imageUrl, FILTER_VALIDATE_URL)) {
                    // If not a URL, convert filename to URL
                    $imageUrl = 'https://savera-admin.ungguldinamika.com/image/' . $imageUrl;
                } else if ($imageUrl && strpos($imageUrl, 'savera_admin') !== false) {
                    // Replace invalid underscore domain with hyphen
                    $imageUrl = str_replace('savera_admin', 'savera-admin', $imageUrl);
                }

                $formattedArticles[] = [
                    'id' => $article->id,
                    'title' => $article->title ?? '',
                    'content' => $article->content ?? '',
                    'image_url' => $imageUrl,
                    'category' => $article->category ?? $article->type ?? 'Artikel',
                    'published_date' => $article->published_date ?? ($article->created_at ? date('d M Y', strtotime($article->created_at)) : ''),
                    'author' => $article->author ?? 'Admin',
                    'updated_at' => $article->updated_at ?? $article->created_at ?? '',
                    'link' => $article->link ?? '',
                    'type' => $article->type ?? ''
                ];
            }

            return response()->json([
                'status' => 'success',
                'data' => $formattedArticles
            ], 200);

        } catch (\Exception $e) {
            Log::error('ArticleController@index error: ' . $e->getMessage());
            return response()->json([
                'status' => 'error',
                'message' => 'Failed to fetch articles: ' . $e->getMessage()
            ], 500);
        }
    }
}
