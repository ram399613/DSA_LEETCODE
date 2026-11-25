
import java.util.*;

class Solution {
    public int smallestUniqueSubarray(int[] nums) {
        int n = nums.length;
        int N = n + 1;

        // Build suffix array with a unique smallest sentinel
        int[] a = new int[N];

        for (int i = 0; i < n; i++) {
            a[i] = nums[i] + 1;
        }

        a[n] = 0;

        int[] sa = new int[N];
        int[] rank = new int[N];
        int[] temp = new int[N];

        int[] cnt = new int[Math.max(N, 100002)];

        // Initial sorting
        for (int x : a) {
            cnt[x]++;
        }

        for (int i = 1; i < cnt.length; i++) {
            cnt[i] += cnt[i - 1];
        }

        for (int i = N - 1; i >= 0; i--) {
            sa[--cnt[a[i]]] = i;
        }

        int classes = 1;
        rank[sa[0]] = 0;

        for (int i = 1; i < N; i++) {
            if (a[sa[i]] != a[sa[i - 1]]) {
                classes++;
            }
            rank[sa[i]] = classes - 1;
        }

        // Doubling algorithm
        for (int len = 1; len < N; len <<= 1) {
            for (int i = 0; i < N; i++) {
                temp[i] = sa[i] - len;
                if (temp[i] < 0) {
                    temp[i] += N;
                }
            }

            Arrays.fill(cnt, 0, classes, 0);

            for (int i = 0; i < N; i++) {
                cnt[rank[temp[i]]]++;
            }

            for (int i = 1; i < classes; i++) {
                cnt[i] += cnt[i - 1];
            }

            for (int i = N - 1; i >= 0; i--) {
                int x = temp[i];
                sa[--cnt[rank[x]]] = x;
            }

            int[] newRank = new int[N];
            int newClasses = 1;

            newRank[sa[0]] = 0;

            for (int i = 1; i < N; i++) {
                int cur = sa[i];
                int prev = sa[i - 1];

                if (rank[cur] != rank[prev] ||
                    rank[(cur + len) % N] !=
                    rank[(prev + len) % N]) {
                    newClasses++;
                }

                newRank[cur] = newClasses - 1;
            }

            rank = newRank;
            classes = newClasses;

            if (classes == N) break;
        }

        // Remove sentinel
        int[] suffix = new int[n];

        for (int i = 1; i < N; i++) {
            suffix[i - 1] = sa[i];
        }

        // Build inverse suffix ranks
        int[] pos = new int[n];

        for (int i = 0; i < n; i++) {
            pos[suffix[i]] = i;
        }

        // Kasai's LCP algorithm
        int[] lcp = new int[n];
        int k = 0;

        for (int i = 0; i < n; i++) {
            int r = pos[i];

            if (r == 0) {
                k = 0;
                continue;
            }

            int j = suffix[r - 1];

            while (i + k < n && j + k < n &&
                   nums[i + k] == nums[j + k]) {
                k++;
            }

            lcp[r] = k;

            if (k > 0) k--;
        }

        // Find minimum unique subarray length
        int ans = n;

        for (int i = 0; i < n; i++) {
            int r = pos[i];

            int maxLcp = lcp[r];

            if (r + 1 < n) {
                maxLcp = Math.max(maxLcp, lcp[r + 1]);
            }

            int required = maxLcp + 1;

            if (required <= n - i) {
                ans = Math.min(ans, required);
            }
        }

        return ans;
    }
}
