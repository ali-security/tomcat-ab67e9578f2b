/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.catalina.webresources;

import org.junit.Assert;
import org.junit.Test;

import org.apache.catalina.WebResourceLockSet.ResourceLock;

/*
 * DirResourceSet.getResource() locks a directory path as requested and then accesses it with a trailing '/'. Both forms
 * must map to the same lock, otherwise a read of one does not block a write or delete of the other (CVE-2024-50379
 * lock bypass fixed upstream by f41f577c).
 */
public class TestDirResourceSetLockKey {

    @Test
    public void testTrailingSlashSharesLock() {
        doTestSharesLock("/dir", "/dir/");
    }


    @Test
    public void testTrailingSlashAndCaseSharesLock() {
        doTestSharesLock("/dir", "/DIR/");
    }


    private void doTestSharesLock(String path1, String path2) {
        DirResourceSet dirResourceSet = new DirResourceSet();
        ResourceLock lock1 = dirResourceSet.lockForRead(path1);
        ResourceLock lock2 = dirResourceSet.lockForRead(path2);
        try {
            Assert.assertSame(lock1, lock2);
        } finally {
            dirResourceSet.unlockForRead(lock2);
            dirResourceSet.unlockForRead(lock1);
        }
    }
}
