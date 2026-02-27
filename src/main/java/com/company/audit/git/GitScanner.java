package com.company.audit.git;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.transport.CredentialsProvider;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * Git repository scanner for cloning and managing repositories.
 * 
 * <p>This class provides functionality to clone, update, and manage Git repositories
 * for the purpose of scanning POM files.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class GitScanner {

    private static final Logger logger = LoggerFactory.getLogger(GitScanner.class);

    private final String repositoryUrl;
    private final String username;
    private final String password;
    private final String token;
    private File localPath;
    private Git git;
    private Repository repository;

    /**
     * Creates a GitScanner with the specified repository URL.
     *
     * @param repositoryUrl The URL of the Git repository
     */
    public GitScanner(String repositoryUrl) {
        this(repositoryUrl, null, null, null);
    }

    /**
     * Creates a GitScanner with authentication credentials.
     *
     * @param repositoryUrl The URL of the Git repository
     * @param username      The username for authentication
     * @param password      The password for authentication
     * @param token         The personal access token for authentication
     */
    public GitScanner(String repositoryUrl, String username, String password, String token) {
        this.repositoryUrl = repositoryUrl;
        this.username = username;
        this.password = password;
        this.token = token;
    }

    /**
     * Clones or opens the repository at the specified local path.
     *
     * @param localDirectory The local directory to clone/open the repository
     * @throws GitException If cloning or opening fails
     */
    public void cloneOrOpen(String localDirectory) throws GitException {
        this.localPath = new File(localDirectory);
        
        try {
            if (localPath.exists() && new File(localPath, ".git").exists()) {
                logger.info("Opening existing repository at: {}", localDirectory);
                openExistingRepository();
            } else {
                logger.info("Cloning repository from: {}", repositoryUrl);
                cloneRepository();
            }
        } catch (GitAPIException | IOException e) {
            throw new GitException("Failed to clone or open repository: " + e.getMessage(), e);
        }
    }

    /**
     * Opens an existing repository.
     *
     * @throws IOException If opening fails
     */
    private void openExistingRepository() throws IOException, GitAPIException {
        FileRepositoryBuilder builder = new FileRepositoryBuilder();
        repository = builder.setGitDir(new File(localPath, ".git"))
                .readEnvironment()
                .findGitDir()
                .build();
        git = new Git(repository);
        
        logger.info("Fetching latest changes...");
        git.fetch()
           .setCredentialsProvider(getCredentialsProvider())
           .call();
    }

    /**
     * Clones the repository.
     *
     * @throws GitAPIException If cloning fails
     */
    private void cloneRepository() throws GitAPIException {
        if (localPath.exists()) {
            deleteDirectory(localPath);
        }
        localPath.mkdirs();

        git = Git.cloneRepository()
                .setURI(repositoryUrl)
                .setDirectory(localPath)
                .setCredentialsProvider(getCredentialsProvider())
                .call();
        repository = git.getRepository();
    }

    /**
     * Checks out the specified branch.
     *
     * @param branchName The name of the branch to checkout
     * @throws GitException If checkout fails
     */
    public void checkoutBranch(String branchName) throws GitException {
        try {
            logger.info("Checking out branch: {}", branchName);
            
            String fullBranchName = branchName;
            if (!branchName.startsWith("refs/")) {
                fullBranchName = "refs/heads/" + branchName;
            }
            
            Ref ref = repository.exactRef(fullBranchName);
            if (ref == null) {
                fullBranchName = "refs/remotes/origin/" + branchName;
                ref = repository.exactRef(fullBranchName);
            }
            
            if (ref == null) {
                throw new GitException("Branch not found: " + branchName);
            }
            
            git.checkout()
               .setName(fullBranchName)
               .call();
               
        } catch (IOException | GitAPIException e) {
            throw new GitException("Failed to checkout branch: " + e.getMessage(), e);
        }
    }

    /**
     * Checks out a specific commit.
     *
     * @param commitHash The commit hash to checkout
     * @throws GitException If checkout fails
     */
    public void checkoutCommit(String commitHash) throws GitException {
        try {
            logger.info("Checking out commit: {}", commitHash);
            git.checkout()
               .setName(commitHash)
               .call();
        } catch (GitAPIException e) {
            throw new GitException("Failed to checkout commit: " + e.getMessage(), e);
        }
    }

    /**
     * Gets the current commit hash.
     *
     * @return The current commit hash
     * @throws GitException If getting the commit fails
     */
    public String getCurrentCommit() throws GitException {
        try {
            ObjectId head = repository.resolve("HEAD");
            return head != null ? head.getName() : null;
        } catch (IOException e) {
            throw new GitException("Failed to get current commit: " + e.getMessage(), e);
        }
    }

    /**
     * Gets the current branch name.
     *
     * @return The current branch name
     * @throws GitException If getting the branch fails
     */
    public String getCurrentBranch() throws GitException {
        try {
            return repository.getBranch();
        } catch (IOException e) {
            throw new GitException("Failed to get current branch: " + e.getMessage(), e);
        }
    }

    /**
     * Gets commit information for a specific hash.
     *
     * @param commitHash The commit hash
     * @return The commit info
     * @throws GitException If getting the commit info fails
     */
    public CommitInfo getCommitInfo(String commitHash) throws GitException {
        try (RevWalk walk = new RevWalk(repository)) {
            ObjectId id = repository.resolve(commitHash);
            if (id == null) {
                throw new GitException("Commit not found: " + commitHash);
            }
            RevCommit commit = walk.parseCommit(id);
            
            return new CommitInfo(
                commit.getName(),
                commit.getAuthorIdent().getName(),
                commit.getAuthorIdent().getEmailAddress(),
                LocalDateTime.ofInstant(
                    Instant.ofEpochSecond(commit.getCommitTime()),
                    ZoneId.systemDefault()
                ),
                commit.getFullMessage()
            );
        } catch (IOException e) {
            throw new GitException("Failed to get commit info: " + e.getMessage(), e);
        }
    }

    /**
     * Gets the list of changed files between two commits.
     *
     * @param fromCommit The starting commit
     * @param toCommit   The ending commit
     * @return List of changed file paths
     * @throws GitException If getting the diff fails
     */
    public List<String> getChangedFiles(String fromCommit, String toCommit) throws GitException {
        try {
            List<String> changedFiles = new ArrayList<>();
            
            ObjectId fromId = repository.resolve(fromCommit);
            ObjectId toId = repository.resolve(toCommit);
            
            if (fromId == null || toId == null) {
                throw new GitException("Invalid commit hash");
            }
            
            Iterable<RevCommit> commits = git.log()
                    .addRange(fromId, toId)
                    .call();
            
            for (RevCommit commit : commits) {
                if (commit.getParentCount() > 0) {
                    RevCommit parent = commit.getParent(0);
                    try (org.eclipse.jgit.diff.DiffFormatter formatter = 
                            new org.eclipse.jgit.diff.DiffFormatter(org.eclipse.jgit.util.io.DisabledOutputStream.INSTANCE)) {
                        formatter.setRepository(repository);
                        formatter.setDetectRenames(true);
                        
                        List<org.eclipse.jgit.diff.DiffEntry> diffs = formatter.scan(parent.getTree(), commit.getTree());
                        for (org.eclipse.jgit.diff.DiffEntry entry : diffs) {
                            String path = entry.getNewPath();
                            if (path != null && !path.equals("/dev/null")) {
                                changedFiles.add(path);
                            }
                        }
                    }
                }
            }
            
            return changedFiles;
        } catch (IOException | GitAPIException e) {
            throw new GitException("Failed to get changed files: " + e.getMessage(), e);
        }
    }

    /**
     * Gets the credentials provider for authentication.
     *
     * @return The credentials provider
     */
    private CredentialsProvider getCredentialsProvider() {
        if (token != null && !token.isEmpty()) {
            return new UsernamePasswordCredentialsProvider(token, "");
        }
        if (username != null && password != null) {
            return new UsernamePasswordCredentialsProvider(username, password);
        }
        return null;
    }

    /**
     * Gets the local repository path.
     *
     * @return The local path
     */
    public File getLocalPath() {
        return localPath;
    }

    /**
     * Gets the repository URL.
     *
     * @return The repository URL
     */
    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    /**
     * Closes the repository and releases resources.
     */
    public void close() {
        if (git != null) {
            git.close();
        }
        if (repository != null) {
            repository.close();
        }
    }

    /**
     * Deletes a directory recursively.
     *
     * @param directory The directory to delete
     */
    private void deleteDirectory(File directory) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteDirectory(file);
                } else {
                    file.delete();
                }
            }
        }
        directory.delete();
    }
}
